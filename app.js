// StudyReward 保護者ポータル
// 使い方: config.js に Firebase のウェブ設定を記入してから開く。
// 連携: 子機アプリのQRコードをスマホカメラで読むと ?pair=<id>:<secret> 付きで開く。

firebase.initializeApp(firebaseConfig);
const auth = firebase.auth();
const db = firebase.firestore();

const SUBJECTS = ["国語", "算数・数学", "理科", "社会", "英語"];
const GRADES = ["小学1年","小学2年","小学3年","小学4年","小学5年","小学6年","中学1年","中学2年","中学3年"];

let attemptsChart = null;
let earnedChart = null;
let childUid = null; // 連携中の子機UID

// ---------- QRペアリング ----------

// URLの ?pair=<id>:<secret> を一時保存（ログイン後に処理）
(function capturePairParam() {
  const params = new URLSearchParams(location.search);
  const pair = params.get("pair");
  if (pair) sessionStorage.setItem("pendingPair", pair);
})();

async function completePendingPairing() {
  const raw = sessionStorage.getItem("pendingPair");
  if (!raw) return;
  const [pairId, secret] = raw.split(":");
  if (!pairId || !secret) { sessionStorage.removeItem("pendingPair"); return; }
  try {
    const ref = db.collection("pairings").doc(pairId);
    const snap = await ref.get();
    if (!snap.exists) throw new Error("ペアリング情報が見つかりません");
    if (snap.data().secret !== secret) throw new Error("ペアリングコードが違います");
    await ref.update({ parentUid: auth.currentUser.uid, status: "linked" });
    // 子機データへのアクセス権を確立（子機アプリ未起動でも保護者が読めるようにする）
    const childId = snap.data().childUid;
    await db.collection("users").doc(childId)
      .collection("meta").doc("link")
      .set({ parentUid: auth.currentUser.uid, pairId: pairId });
    sessionStorage.removeItem("pendingPair");
    childUid = childId;
    showMsg("端末との連携が完了しました！", "#43A047");
  } catch (e) {
    showMsg("連携に失敗: " + e.message, "#C62828");
  }
}

async function findLinkedChild() {
  const snap = await db.collection("pairings")
    .where("parentUid", "==", auth.currentUser.uid).get();
  if (!snap.empty) {
    // updatedAt降順で最新の連携を採用
    const docs = snap.docs
      .map((d) => ({ doc: d, ts: d.data().updatedAt?.toMillis?.() ?? 0 }))
      .sort((a, b) => b.ts - a.ts);
    const latest = docs[0];
    childUid = latest.doc.data().childUid;
    // リンク情報が無ければ補完（子機アプリ未起動でも保護者が読めるようにする）
    try {
      await db.collection("users").doc(childUid)
        .collection("meta").doc("link")
        .set({ parentUid: auth.currentUser.uid, pairId: latest.doc.id });
    } catch (_) { /* ルール未更新の場合は無視（子機側が後で書く） */ }
  }
}

function userCol() {
  // 連携済み子機のデータを操作。未連携なら自分のuid（空データ）
  return db.collection("users").doc(childUid || auth.currentUser.uid);
}

// ---------- 認証 ----------

document.getElementById("googleLoginBtn").addEventListener("click", async () => {
  const errEl = document.getElementById("loginError");
  errEl.textContent = "";
  try {
    const provider = new firebase.auth.GoogleAuthProvider();
    await auth.signInWithPopup(provider);
  } catch (e) {
    errEl.textContent = "ログインに失敗しました: " + e.message;
  }
});

auth.onAuthStateChanged(async (user) => {
  document.getElementById("loginView").classList.toggle("hidden", !!user);
  document.getElementById("appView").classList.toggle("hidden", !user);
  if (user) {
    document.getElementById("userArea").innerHTML =
      `<span>${escapeHtml(user.email)}</span>
       <button class="btn-small" id="logoutBtn">ログアウト</button>`;
    document.getElementById("logoutBtn").addEventListener("click", () => auth.signOut());

    childUid = null;
    await completePendingPairing();
    if (!childUid) await findLinkedChild();
    updateLinkStatus();
    loadDashboard();
    loadSettings();
    loadAnnouncements();
  }
});

function updateLinkStatus() {
  const el = document.getElementById("linkStatus");
  if (!el) return;
  el.innerHTML = childUid
    ? `<span class="badge ok">連携済み</span> 端末ID: ${escapeHtml(childUid.slice(0, 8))}…`
    : `<span class="badge warn">未連携</span> お子様のスマホアプリに表示されるQRコードを、このページを開いたスマホのカメラで読み取ってください`;
}

function showMsg(text, color) {
  const el = document.getElementById("globalMsg");
  if (!el) return;
  el.textContent = text;
  el.style.color = color || "#4E342E";
  setTimeout(() => { el.textContent = ""; }, 5000);
}

// ---------- タブ ----------

document.querySelectorAll(".tab").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((b) => b.classList.remove("active"));
    document.querySelectorAll(".tab-pane").forEach((p) => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById("tab-" + btn.dataset.tab).classList.add("active");
    if (btn.dataset.tab === "history") loadHistory();
  });
});

// ---------- データ取得 ----------

async function fetchAttempts() {
  const snap = await userCol().collection("attempts")
    .orderBy("timestamp", "desc").limit(500).get();
  return snap.docs.map((d) => ({ id: d.id, ...d.data() }));
}

function fmtSeconds(sec) {
  const m = Math.floor(sec / 60), s = sec % 60;
  return m > 0 ? `${m}分${s}秒` : `${s}秒`;
}
function fmtDate(ts) {
  if (!ts) return "-";
  const d = ts.toDate ? ts.toDate() : new Date(ts);
  return d.toLocaleString("ja-JP", { month: "numeric", day: "numeric", hour: "2-digit", minute: "2-digit" });
}
function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

// ---------- ダッシュボード ----------

async function loadDashboard() {
  const attempts = await fetchAttempts();
  const totalQ = attempts.reduce((a, x) => a + (x.total || 0), 0);
  const totalC = attempts.reduce((a, x) => a + (x.correct || 0), 0);
  const totalEarned = attempts.reduce((a, x) => a + (x.earnedSeconds || 0), 0);

  document.getElementById("statAttempts").textContent = attempts.length + "回";
  document.getElementById("statCorrect").textContent = totalC + "問";
  document.getElementById("statEarned").textContent = fmtSeconds(totalEarned);
  document.getElementById("statAccuracy").textContent =
    totalQ ? Math.round((totalC / totalQ) * 100) + "%" : "-";

  // 教科別
  const bySubject = {};
  attempts.forEach((a) => {
    const s = a.subject || "?";
    bySubject[s] = bySubject[s] || { c: 0, t: 0, n: 0 };
    bySubject[s].c += a.correct || 0;
    bySubject[s].t += a.total || 0;
    bySubject[s].n++;
  });
  const cards = document.getElementById("subjectCards");
  cards.innerHTML = Object.keys(bySubject).sort().map((s) => {
    const v = bySubject[s];
    const acc = v.t ? Math.round((v.c / v.t) * 100) : 0;
    return `<div class="subject-card">
      <div class="name">${escapeHtml(s)}</div>
      <div class="acc">${acc}%</div>
      <div class="detail">${v.c}/${v.t}問・${v.n}回挑戦</div>
    </div>`;
  }).join("") || '<p class="note">まだ学習記録がありません</p>';

  // 直近10件
  const tbody = document.querySelector("#recentTable tbody");
  tbody.innerHTML = attempts.slice(0, 10).map((a) => `
    <tr>
      <td>${fmtDate(a.timestamp)}</td>
      <td>${escapeHtml(a.grade || "-")}</td>
      <td>${escapeHtml(a.subject || "-")}</td>
      <td>${a.correct}/${a.total}問</td>
      <td>+${fmtSeconds(a.earnedSeconds || 0)}</td>
    </tr>`).join("") || '<tr><td colspan="5">記録なし</td></tr>';
}

// ---------- 設定 ----------

async function loadSettings() {
  const doc = await userCol().collection("settings").doc("main").get();
  const d = doc.exists ? doc.data() : {};
  document.getElementById("setReward").value = Math.round((d.rewardSeconds ?? 60) / 60);
  document.getElementById("setBonus").value = Math.round((d.perfectBonusSeconds ?? 180) / 60);
  document.getElementById("setInitial").value = Math.round((d.initialSeconds ?? 600) / 60);
  document.getElementById("setDailyLimit").value = Math.round((d.dailyLimitSeconds ?? 0) / 60);
  document.getElementById("setMonitor").checked = d.monitorEnabled !== false;
}

document.getElementById("saveSettingsBtn").addEventListener("click", async () => {
  const msg = document.getElementById("settingsMsg");
  msg.textContent = "";
  if (!childUid) { msg.textContent = "先に端末と連携してください"; msg.style.color = "#C62828"; return; }
  try {
    await userCol().collection("settings").doc("main").set({
      rewardSeconds: parseInt(document.getElementById("setReward").value || "0") * 60,
      perfectBonusSeconds: parseInt(document.getElementById("setBonus").value || "0") * 60,
      initialSeconds: parseInt(document.getElementById("setInitial").value || "0") * 60,
      dailyLimitSeconds: parseInt(document.getElementById("setDailyLimit").value || "0") * 60,
      monitorEnabled: document.getElementById("setMonitor").checked,
      updatedAt: firebase.firestore.FieldValue.serverTimestamp()
    }, { merge: true });
    msg.textContent = "保存しました。スマホに反映されます。";
  } catch (e) {
    msg.textContent = "保存に失敗: " + e.message;
    msg.style.color = "#C62828";
  }
});

// ---------- お知らせ ----------

document.getElementById("sendAnnounceBtn").addEventListener("click", async () => {
  const msg = document.getElementById("announceMsg");
  const title = document.getElementById("annTitle").value.trim();
  const body = document.getElementById("annBody").value.trim();
  msg.textContent = "";
  if (!childUid) { msg.textContent = "先に端末と連携してください"; msg.style.color = "#C62828"; return; }
  if (!title || !body) { msg.textContent = "タイトルと本文を入力してください"; msg.style.color = "#C62828"; return; }
  try {
    await userCol().collection("announcements").add({
      title, body,
      createdAt: firebase.firestore.FieldValue.serverTimestamp()
    });
    document.getElementById("annTitle").value = "";
    document.getElementById("annBody").value = "";
    msg.textContent = "送信しました";
    msg.style.color = "#43A047";
    loadAnnouncements();
  } catch (e) {
    msg.textContent = "送信失敗: " + e.message;
    msg.style.color = "#C62828";
  }
});

async function loadAnnouncements() {
  const snap = await userCol().collection("announcements")
    .orderBy("createdAt", "desc").limit(20).get();
  document.getElementById("announceHistory").innerHTML = snap.docs.map((d) => {
    const a = d.data();
    return `<li><strong>${escapeHtml(a.title)}</strong><br>${escapeHtml(a.body)}
      <div class="date">${fmtDate(a.createdAt)}</div></li>`;
  }).join("") || "<li>まだお知らせはありません</li>";
}

// ---------- 履歴グラフ ----------

async function loadHistory() {
  const attempts = await fetchAttempts();

  // 日別集計
  const byDay = {};
  attempts.forEach((a) => {
    const d = a.timestamp && a.timestamp.toDate ? a.timestamp.toDate() : new Date(a.timestamp || 0);
    const key = d.toISOString().slice(0, 10);
    byDay[key] = (byDay[key] || 0) + 1;
  });
  const days = Object.keys(byDay).sort();
  if (attemptsChart) attemptsChart.destroy();
  attemptsChart = new Chart(document.getElementById("attemptsChart"), {
    type: "bar",
    data: {
      labels: days.map((d) => d.slice(5)),
      datasets: [{ label: "学習回数", data: days.map((d) => byDay[d]), backgroundColor: "#7E57C2" }]
    },
    options: { plugins: { legend: { display: false } } }
  });

  // 教科別獲得時間
  const bySubjectEarned = {};
  attempts.forEach((a) => {
    const s = a.subject || "?";
    bySubjectEarned[s] = (bySubjectEarned[s] || 0) + (a.earnedSeconds || 0);
  });
  const subjects = Object.keys(bySubjectEarned);
  if (earnedChart) earnedChart.destroy();
  earnedChart = new Chart(document.getElementById("earnedChart"), {
    type: "bar",
    data: {
      labels: subjects,
      datasets: [{ label: "獲得時間(秒)", data: subjects.map((s) => bySubjectEarned[s]), backgroundColor: "#FF8A65" }]
    },
    options: { plugins: { legend: { display: false } } }
  });
}

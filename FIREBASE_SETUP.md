# StudyReward — Firebase連携 セットアップ手順

## 1. Firebaseプロジェクト作成

1. https://console.firebase.google.com でプロジェクトを作成（例: `studyreward-xxxx`）
2. **Authentication** → ログイン方法 → **Google** を有効化
3. **Firestore Database** → データベースを作成（本番モード）
4. 左メニュー **Rules** に `firestore.rules` の内容を貼り付けて公開

## 2. Androidアプリ連携

1. Firebase Console → プロジェクト設定 → Androidアプリ追加
   - パッケージ名: `jp.studyreward.app`
2. `google-services.json` をダウンロード → `app/` フォルダに配置
   - ※ `.gitignore` 済み。リポジトリにはコミットしないこと
3. 同じくプロジェクト設定 → **ウェブアプリ**を追加 → `appId` 等を確認
4. Googleログインに必要な **Web用 OAuth クライアントID** を取得:
   - Firebase Console → Authentication → ログイン方法 → Google → ウェブSDK設定 の「ウェブクライアントID」
   - または Google Cloud Console → APIとサービス → 認証情報 → 「ウェブ アプリケーション」のクライアントID
5. `local.properties` に追記:
   ```
   firebaseWebClientId=xxxxx.apps.googleusercontent.com
   ```
   （`google-services.json` があれば自動で入る場合もある）

## 3. Web管理サイト

`admin-site/` フォルダ:

1. Firebase Console → プロジェクト設定 → ウェブアプリの設定値を `config.js` に記入
2. ローカル確認: `admin-site/` で簡易サーバー起動
   ```
   npx serve admin-site
   ```
3. GitHub Pages で公開する場合:
   - GitHubリポジトリの Settings → Pages → `admin-site` フォルダを指定（またはルート）

## 4. 動作フロー

- アプリで「保護者ポータル連携」→ Googleログイン → Firestoreに `users/{uid}` が作成される
- クイズ完了 → `users/{uid}/attempts/` に学習記録が保存される
- Webサイトで設定変更 → `users/{uid}/settings/main` に保存 → アプリがリアルタイムでDataStoreに反映
- Webサイトでお知らせ送信 → アプリのホームにダイアログ表示（1回だけ）

## 5. Firebase AI Logic（AI問題生成・ヒント・復習）

AI機能（「AI生成」クイズ、ヒントボタン、成績画面の「AIで復習クイズ」）を使うには：

1. Firebase Console → プロジェクト設定 → 「Firebase AI Logic」を開き「始める」
   - 初回は **Blaze（従量課金）プランへのアップグレード**が必要な場合があります
     （無料枠あり: Geminiの1日あたりリクエスト上限内なら実質無料）
2. モデルは `gemini-2.5-flash` を使用（`AiManager.kt` の `MODEL_NAME` で変更可）
3. 「答えを教えない」制御:
   - システム指示でモデルに正解を教えることを禁止
   - ヒントは解答前のみ表示、解説は解答後のみ表示するUI設計

## Firestoreデータ構造

```
users/{uid}/
  settings/main    … { rewardSeconds, perfectBonusSeconds, initialSeconds, dailyLimitSeconds, monitorEnabled, updatedAt }
  attempts/{id}    … { grade, subject, total, correct, earnedSeconds, timestamp }
  announcements/{id} … { title, body, createdAt }
```

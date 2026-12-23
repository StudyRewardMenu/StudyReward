package jp.studyreward.app.data

internal fun englishPresets(): List<QuestionEntity> = listOf(
    // ===== 小学1年 英語 =====
    // --- あいさつ・自己紹介 ---
    QU(Grade.G1, Subject.ENGLISH, "あいさつ・自己紹介", "朝、学校で会ったときのあいさつは？", "Good morning", "Good night", "Goodbye", "Thank you", 0),
    QU(Grade.G1, Subject.ENGLISH, "あいさつ・自己紹介", "「おはようございます」を英語で言うと？", "Good night", "Good afternoon", "Good morning", "Good evening", 2),
    QU(Grade.G1, Subject.ENGLISH, "あいさつ・自己紹介", "自己紹介で「私の名前はケンです」と言うとき「私」は？", "I", "You", "He", "She", 0),
    QU(Grade.G1, Subject.ENGLISH, "あいさつ・自己紹介", "「ありがとう」を英語で言うと？", "Sorry", "Hello", "Thank you", "Please", 2),
    QU(Grade.G1, Subject.ENGLISH, "あいさつ・自己紹介", "「さようなら」を英語で言うと？", "Goodbye", "Good morning", "Yes", "No", 0),
    // --- 数字・色・動物の名前 ---
    QU(Grade.G1, Subject.ENGLISH, "数字・色・動物の名前", "「りんご」を英語で言うと？", "banana", "apple", "orange", "grape", 1),
    QU(Grade.G1, Subject.ENGLISH, "数字・色・動物の名前", "「ねこ」を英語で言うと？", "dog", "bird", "cat", "fish", 2),
    QU(Grade.G1, Subject.ENGLISH, "数字・色・動物の名前", "「1」を英語で言うと？", "one", "two", "three", "ten", 0),
    QU(Grade.G1, Subject.ENGLISH, "数字・色・動物の名前", "「5」を英語で言うと？", "four", "six", "five", "fifty", 2),
    QU(Grade.G1, Subject.ENGLISH, "数字・色・動物の名前", "「赤」を英語で言うと？", "blue", "red", "green", "yellow", 1),
    // --- 身のまわりの単語 ---
    QU(Grade.G1, Subject.ENGLISH, "身のまわりの単語", "「本」を英語で言うと？", "pen", "desk", "book", "bag", 2),
    QU(Grade.G1, Subject.ENGLISH, "身のまわりの単語", "「ペン」を英語で言うと？", "pencil", "pen", "ruler", "eraser", 1),
    QU(Grade.G1, Subject.ENGLISH, "身のまわりの単語", "「机」を英語で言うと？", "chair", "desk", "door", "window", 1),
    QU(Grade.G1, Subject.ENGLISH, "身のまわりの単語", "「手」を英語で言うと？", "foot", "head", "arm", "hand", 3),
    QU(Grade.G1, Subject.ENGLISH, "身のまわりの単語", "「青」を英語で言うと？", "red", "green", "blue", "black", 2),
    // --- 家族の名前 ---
    QU(Grade.G1, Subject.ENGLISH, "家族の名前", "「父」を英語で言うと？", "mother", "father", "sister", "uncle", 1, "「父」は「father」です。"),
    QU(Grade.G1, Subject.ENGLISH, "家族の名前", "「姉」を英語で言うと？", "sister", "brother", "aunt", "grandmother", 0),
    QU(Grade.G1, Subject.ENGLISH, "家族の名前", "「おじ」を英語で言うと？", "uncle", "cousin", "nephew", "grandfather", 0),
    QU(Grade.G1, Subject.ENGLISH, "家族の名前", "「祖母」を英語で言うと？", "grandfather", "grandmother", "mother", "aunt", 1),
    QU(Grade.G1, Subject.ENGLISH, "家族の名前", "「家族」を英語で言うと？", "school", "friend", "family", "teacher", 2),
    // ===== 小学2年 英語 =====
    // --- 家族・学校の単語 ---
    QU(Grade.G2, Subject.ENGLISH, "家族・学校の単語", "「母」を英語で言うと？", "father", "mother", "sister", "aunt", 1),
    QU(Grade.G2, Subject.ENGLISH, "家族・学校の単語", "「兄」を英語で言うと？", "brother", "sister", "father", "uncle", 0),
    QU(Grade.G2, Subject.ENGLISH, "家族・学校の単語", "「学校」を英語で言うと？", "home", "store", "school", "park", 2),
    QU(Grade.G2, Subject.ENGLISH, "家族・学校の単語", "「教室」を英語で言うと？", "kitchen", "bedroom", "classroom", "garden", 2),
    QU(Grade.G2, Subject.ENGLISH, "家族・学校の単語", "「友だち」を英語で言うと？", "teacher", "family", "friend", "student", 2),
    // --- 食べ物・飲み物の名前 ---
    QU(Grade.G2, Subject.ENGLISH, "食べ物・飲み物の名前", "「パン」を英語で言うと？", "rice", "bread", "meat", "fish", 1),
    QU(Grade.G2, Subject.ENGLISH, "食べ物・飲み物の名前", "「牛乳」を英語で言うと？", "juice", "water", "tea", "milk", 3),
    QU(Grade.G2, Subject.ENGLISH, "食べ物・飲み物の名前", "「水」を英語で言うと？", "milk", "bread", "water", "soup", 2),
    QU(Grade.G2, Subject.ENGLISH, "食べ物・飲み物の名前", "「卵」を英語で言うと？", "fish", "egg", "meat", "apple", 1),
    QU(Grade.G2, Subject.ENGLISH, "食べ物・飲み物の名前", "「ジュース」を英語で言うと？", "milk", "water", "juice", "bread", 2),
    // --- 日常動作・簡単な文 ---
    QU(Grade.G2, Subject.ENGLISH, "日常動作・簡単な文", "「私は学生です」を英語で言うと？", "I am a student.", "You are a student.", "He is a student.", "She is a student.", 0),
    QU(Grade.G2, Subject.ENGLISH, "日常動作・簡単な文", "「これは本です」を英語で言うと？", "This is a pen.", "That is a book.", "This is a book.", "It is a bag.", 2),
    QU(Grade.G2, Subject.ENGLISH, "日常動作・簡単な文", "「それはペンです」の「それ」は？", "This", "That", "It", "I", 2),
    QU(Grade.G2, Subject.ENGLISH, "日常動作・簡単な文", "「私は〜が好きです」の「〜が好きです」は？", "like", "want", "have", "go", 0),
    QU(Grade.G2, Subject.ENGLISH, "日常動作・簡単な文", "「こんにちは」を英語で言うと？", "Hello", "Goodbye", "Good night", "Thank you", 0),
    // --- 場所・位置のことば ---
    QU(Grade.G2, Subject.ENGLISH, "場所・位置のことば", "「〜の中に」を英語で言うと？", "in", "on", "under", "to", 0, "「中に」は「in」を使います。"),
    QU(Grade.G2, Subject.ENGLISH, "場所・位置のことば", "「〜のそばに」を英語で言うと？", "near", "far", "between", "behind", 0),
    QU(Grade.G2, Subject.ENGLISH, "場所・位置のことば", "「The cat is under the desk.」の意味は？", "ねこは机の上にいる。", "ねこは机の下にいる。", "ねこは机の横にいる。", "ねこは机の中にいる。", 1),
    QU(Grade.G2, Subject.ENGLISH, "場所・位置のことば", "「〜の前に」を英語で言うと？", "behind", "in front of", "between", "over", 1),
    QU(Grade.G2, Subject.ENGLISH, "場所・位置のことば", "「公園」を英語で言うと？", "store", "park", "house", "station", 1),
    // ===== 小学3年 英語 =====
    // --- be動詞入門 ---
    QU(Grade.G3, Subject.ENGLISH, "be動詞入門", "「I」の後にくるbe動詞は？", "is", "am", "are", "be", 1),
    QU(Grade.G3, Subject.ENGLISH, "be動詞入門", "「You」の後にくるbe動詞は？", "is", "am", "are", "was", 2),
    QU(Grade.G3, Subject.ENGLISH, "be動詞入門", "「He」の後にくるbe動詞は？", "is", "am", "are", "be", 0),
    QU(Grade.G3, Subject.ENGLISH, "be動詞入門", "「〜ではありません」を英語で言うと？", "not", "no", "don't", "doesn't", 0, "「〜ではありません」は「not」を使います。"),
    QU(Grade.G3, Subject.ENGLISH, "be動詞入門", "「私は学生ではありません」を英語で言うと？", "I am not a student.", "I not am a student.", "I don't a student.", "I is not a student.", 0),
    // --- 疑問文 ---
    QU(Grade.G3, Subject.ENGLISH, "疑問文", "「Are you a student?」の答え方として正しいものは？", "Yes, I am.", "Yes, I is.", "Yes, you are.", "Yes, it is.", 0),
    QU(Grade.G3, Subject.ENGLISH, "疑問文", "「あなたは生徒ですか？」を英語で言うと？", "You are a student?", "Are you a student?", "Is you a student?", "Do you a student?", 1),
    QU(Grade.G3, Subject.ENGLISH, "疑問文", "「Is he your friend?」の意味は？", "彼はあなたの友だちです。", "彼はあなたの友だちですか。", "あなたは彼の友だちです。", "彼は友だちがいます。", 1),
    QU(Grade.G3, Subject.ENGLISH, "疑問文", "「〜ですか？」という文の終わりは？", "?", ".", "!", ",", 0),
    QU(Grade.G3, Subject.ENGLISH, "疑問文", "「Are they students?」に対して「はい、そうです」は？", "Yes, they are.", "Yes, they is.", "Yes, we are.", "Yes, it is.", 0),
    // --- 季節・食べ物 ---
    QU(Grade.G3, Subject.ENGLISH, "季節・食べ物", "「春」を英語で言うと？", "summer", "autumn", "winter", "spring", 3),
    QU(Grade.G3, Subject.ENGLISH, "季節・食べ物", "「夏」を英語で言うと？", "summer", "spring", "autumn", "winter", 0),
    QU(Grade.G3, Subject.ENGLISH, "季節・食べ物", "「魚」を英語で言うと？", "meat", "fish", "rice", "bread", 1),
    QU(Grade.G3, Subject.ENGLISH, "季節・食べ物", "「米・ごはん」を英語で言うと？", "bread", "rice", "soup", "milk", 1),
    QU(Grade.G3, Subject.ENGLISH, "季節・食べ物", "「秋」を英語で言うと？", "spring", "autumn", "winter", "summer", 1),
    // --- 代名詞と所有 ---
    QU(Grade.G3, Subject.ENGLISH, "代名詞と所有", "「彼ら」を英語で言うと？", "them", "they", "their", "theirs", 1, "「彼ら」は代名詞「they」です。"),
    QU(Grade.G3, Subject.ENGLISH, "代名詞と所有", "「私の」を英語で言うと？", "my", "mine", "me", "I", 0),
    QU(Grade.G3, Subject.ENGLISH, "代名詞と所有", "「彼女の友だち」を英語で言うと？", "her friend", "she friend", "hers friend", "she's friend", 0),
    QU(Grade.G3, Subject.ENGLISH, "代名詞と所有", "「They are my brothers.」の意味は？", "彼らは私の兄弟だ。", "彼らは私の友だちだ。", "彼らは私の家族ではない。", "彼らは私の先生だ。", 0),
    QU(Grade.G3, Subject.ENGLISH, "代名詞と所有", "「それら」を英語で言うと？", "it", "they", "them", "these", 3),
    // ===== 小学4年 英語 =====
    // --- 一般動詞 ---
    QU(Grade.G4, Subject.ENGLISH, "一般動詞", "「私は毎日走ります」を英語で言うと？", "I run every day.", "I runs every day.", "I running every day.", "I ran every day.", 0),
    QU(Grade.G4, Subject.ENGLISH, "一般動詞", "「I」の後にくる一般動詞の形は？", "原形", "-s形", "-ing形", "過去形", 0, "「I」の後は動詞の原形を使います。"),
    QU(Grade.G4, Subject.ENGLISH, "一般動詞", "「He plays soccer.」の「plays」の形は？", "原形", "-s形", "-ing形", "過去形", 1),
    QU(Grade.G4, Subject.ENGLISH, "一般動詞", "「食べる」を英語で言うと？", "drink", "eat", "read", "write", 1),
    QU(Grade.G4, Subject.ENGLISH, "一般動詞", "「読書する」を英語で言うと？", "write", "play", "study", "read", 3),
    // --- 疑問詞 ---
    QU(Grade.G4, Subject.ENGLISH, "疑問詞", "「何」を表す疑問詞は？", "who", "where", "what", "when", 2),
    QU(Grade.G4, Subject.ENGLISH, "疑問詞", "「誰」を表す疑問詞は？", "who", "what", "where", "why", 0),
    QU(Grade.G4, Subject.ENGLISH, "疑問詞", "「どこ」を表す疑問詞は？", "when", "where", "who", "which", 1),
    QU(Grade.G4, Subject.ENGLISH, "疑問詞", "「いつ」を表す疑問詞は？", "what", "why", "when", "where", 2),
    QU(Grade.G4, Subject.ENGLISH, "疑問詞", "「なぜ」を表す疑問詞は？", "what", "why", "who", "how", 1),
    // --- 曜日・季節・日付 ---
    QU(Grade.G4, Subject.ENGLISH, "曜日・季節・日付", "「月曜日」を英語で言うと？", "Sunday", "Monday", "Friday", "Tuesday", 1),
    QU(Grade.G4, Subject.ENGLISH, "曜日・季節・日付", "「土曜日」を英語で言うと？", "Saturday", "Sunday", "Wednesday", "Thursday", 0),
    QU(Grade.G4, Subject.ENGLISH, "曜日・季節・日付", "「冬」を英語で言うと？", "spring", "summer", "autumn", "winter", 3),
    QU(Grade.G4, Subject.ENGLISH, "曜日・季節・日付", "「12月」を英語で言うと？", "November", "December", "October", "January", 1),
    QU(Grade.G4, Subject.ENGLISH, "曜日・季節・日付", "「今年」を英語で言うと？", "last year", "next year", "this year", "every year", 2),
    // --- 現在進行形 ---
    QU(Grade.G4, Subject.ENGLISH, "現在進行形", "「〜しています」を表す形は？", "be動詞 + ~ing", "have + 過去分詞", "will + 動詞", "did + 動詞", 0, "現在進行形はbe動詞に~ingをつけます。"),
    QU(Grade.G4, Subject.ENGLISH, "現在進行形", "「I am playing soccer now.」の意味は？", "私は今サッカーをしている。", "私は昨日サッカーをした。", "私は明日サッカーをする。", "私はサッカーが好きだ。", 0),
    QU(Grade.G4, Subject.ENGLISH, "現在進行形", "「She is reading a book.」の「is reading」は？", "過去形", "現在進行形", "未来形", "命令形", 1),
    QU(Grade.G4, Subject.ENGLISH, "現在進行形", "「run」の~ing形は？", "runing", "running", "runned", "raning", 1),
    QU(Grade.G4, Subject.ENGLISH, "現在進行形", "「They are watching TV.」の「they」の意味に合う日本語は？", "彼らはテレビを見ている。", "彼女はテレビを見ている。", "彼らはテレビを見た。", "彼らはテレビを見たい。", 0),
    // ===== 小学5年 英語 =====
    // --- 現在完了入門 ---
    QU(Grade.G5, Subject.ENGLISH, "現在完了入門", "「〜したことがある」を表す形は？", "have + 過去分詞", "will + 動詞", "be + 動詞ing", "did + 動詞", 0),
    QU(Grade.G5, Subject.ENGLISH, "現在完了入門", "「I have been to Kyoto.」の意味は？", "私は京都に行ったことがある。", "私は京都に行きます。", "私は京都に行きたい。", "私は京都に行った。", 0),
    QU(Grade.G5, Subject.ENGLISH, "現在完了入門", "「She has finished her homework.」の「has」の主語は？", "I", "You", "She", "They", 2),
    QU(Grade.G5, Subject.ENGLISH, "現在完了入門", "「〜したばかり」を表すのは？", "just", "yet", "already", "ever", 0),
    QU(Grade.G5, Subject.ENGLISH, "現在完了入門", "「I have lived here for ten years.」の「for ten years」は？", "期間を表す", "場所を表す", "理由を表す", "未来を表す", 0),
    // --- 比較級 ---
    QU(Grade.G5, Subject.ENGLISH, "比較級", "「tall」の比較級は？", "taller", "tallest", "more tall", "most tall", 0),
    QU(Grade.G5, Subject.ENGLISH, "比較級", "「beautiful」の比較級は？", "beautifuller", "more beautiful", "most beautiful", "beautifullest", 1),
    QU(Grade.G5, Subject.ENGLISH, "比較級", "「good」の比較級は？", "gooder", "better", "best", "more good", 1),
    QU(Grade.G5, Subject.ENGLISH, "比較級", "「My bag is bigger than yours.」の意味は？", "私のかばんはあなたのより大きい。", "私のかばんはあなたのより小さい。", "私のかばんはあなたのものと同じだ。", "私のかばんはあなたのではない。", 0),
    QU(Grade.G5, Subject.ENGLISH, "比較級", "「〜より」の比較を表す語は？", "than", "then", "that", "this", 0),
    // --- 前置詞 ---
    QU(Grade.G5, Subject.ENGLISH, "前置詞", "「〜の上に」を表す前置詞は？", "under", "on", "in", "at", 1),
    QU(Grade.G5, Subject.ENGLISH, "前置詞", "「〜の下に」を表す前置詞は？", "over", "under", "between", "behind", 1),
    QU(Grade.G5, Subject.ENGLISH, "前置詞", "「時刻」を表す前置詞は？", "at", "on", "in", "to", 0),
    QU(Grade.G5, Subject.ENGLISH, "前置詞", "「月曜日に」を英語で言うと？", "on Monday", "at Monday", "in Monday", "to Monday", 0),
    QU(Grade.G5, Subject.ENGLISH, "前置詞", "「〜と〜の間に」を表す前置詞は？", "among", "between", "amongst", "inside", 1),
    // --- 未来表現・助動詞 ---
    QU(Grade.G5, Subject.ENGLISH, "未来表現・助動詞", "「will + 動詞の原形」は何を表す？", "過去", "未来", "現在", "命令", 1, "willは未来を表します。"),
    QU(Grade.G5, Subject.ENGLISH, "未来表現・助動詞", "「〜するつもりだ」を表すのは？", "want", "going to", "must", "did", 1),
    QU(Grade.G5, Subject.ENGLISH, "未来表現・助動詞", "「〜しなければならない」を表す助動詞は？", "must", "may", "can", "will", 0),
    QU(Grade.G5, Subject.ENGLISH, "未来表現・助動詞", "「〜してもよい」を表す助動詞は？", "may", "must", "should", "will", 0),
    QU(Grade.G5, Subject.ENGLISH, "未来表現・助動詞", "「I will visit Kyoto next week.」の意味は？", "私は先週京都を訪れた。", "私は来週京都を訪れる予定だ。", "私は毎週京都を訪れる。", "私は京都に行きたい。", 1),
    // ===== 小学6年 英語 =====
    // --- 受動態入門 ---
    QU(Grade.G6, Subject.ENGLISH, "受動態入門", "「This book is written by him.」の意味は？", "この本は彼が書いた。", "この本は彼によって書かれた。", "彼は本を読んだ。", "この本は彼に書かせる。", 1),
    QU(Grade.G6, Subject.ENGLISH, "受動態入門", "「be動詞 + 過去分詞」はどんな形？", "受動態", "能動態", "未来形", "命令文", 0),
    QU(Grade.G6, Subject.ENGLISH, "受動態入門", "「英語は多くの人に話されている」を英語で言うと？", "English is spoken by many people.", "Many people speak English.", "English speaks many people.", "Many people are spoken English.", 0),
    QU(Grade.G6, Subject.ENGLISH, "受動態入門", "「〜によって」の前置詞は？", "with", "by", "for", "from", 1),
    QU(Grade.G6, Subject.ENGLISH, "受動態入門", "「The window was broken.」の意味は？", "窓が壊れた。", "窓を壊した。", "窓は壊れる。", "窓を壊すつもりだ。", 0),
    // --- 不定詞 ---
    QU(Grade.G6, Subject.ENGLISH, "不定詞", "「〜すること」を表す「to + 動詞の原形」は？", "不定詞", "動名詞", "過去形", "受動態", 0),
    QU(Grade.G6, Subject.ENGLISH, "不定詞", "「I want to play tennis.」の意味は？", "私はテニスをしたい。", "私はテニスをしている。", "私はテニスをした。", "私はテニスをするつもりだった。", 0),
    QU(Grade.G6, Subject.ENGLISH, "不定詞", "「I went to the park to play.」の「to play」は？", "目的を表す", "理由を表す", "結果を表す", "条件を表す", 0),
    QU(Grade.G6, Subject.ENGLISH, "不定詞", "「〜するために」を英語で言うと？", "to + 動詞", "~ing", "will", "must", 0),
    QU(Grade.G6, Subject.ENGLISH, "不定詞", "「It is fun to swim.」の意味は？", "泳ぐのは楽しい。", "泳ぎたい。", "泳いだ。", "泳ぐべきだ。", 0),
    // --- 接続詞 ---
    QU(Grade.G6, Subject.ENGLISH, "接続詞", "「そして」を表す接続詞は？", "and", "but", "or", "so", 0),
    QU(Grade.G6, Subject.ENGLISH, "接続詞", "「しかし」を表す接続詞は？", "and", "but", "or", "because", 1),
    QU(Grade.G6, Subject.ENGLISH, "接続詞", "「〜なので」を表す接続詞は？", "because", "but", "or", "so", 0),
    QU(Grade.G6, Subject.ENGLISH, "接続詞", "「I was tired, so I went to bed.」の意味は？", "疲れたので寝た。", "疲れたが寝た。", "疲れたか寝た。", "疲れても寝なかった。", 0),
    QU(Grade.G6, Subject.ENGLISH, "接続詞", "「か」を表す接続詞は？", "and", "or", "but", "so", 1),
    // --- 関係代名詞入門 ---
    QU(Grade.G6, Subject.ENGLISH, "関係代名詞入門", "「who」はどんなときに使う？", "人を指すとき", "物を指すとき", "場所を指すとき", "時間を指すとき", 0),
    QU(Grade.G6, Subject.ENGLISH, "関係代名詞入門", "「which」はどんなときに使う？", "人を指すとき", "物を指すとき", "理由を指すとき", "程度を指すとき", 1),
    QU(Grade.G6, Subject.ENGLISH, "関係代名詞入門", "「The girl who is my sister」はどんな意味？", "私の姉である女の子", "私の姉のいる女の子", "女の子が私の姉だ", "私と姉の女の子", 0),
    QU(Grade.G6, Subject.ENGLISH, "関係代名詞入門", "「the book which I read」の意味は？", "私が読んだ本", "本を読んだ人", "本を売る店", "読んでいる本", 0),
    QU(Grade.G6, Subject.ENGLISH, "関係代名詞入門", "関係代名詞「that」はどんなときに使える？", "人と物の両方に使える", "人だけに使える", "物だけに使える", "場所だけに使える", 0),
    // ===== 中学1年 英語 =====
    // --- be動詞と一般動詞 ---
    QU(Grade.J1, Subject.ENGLISH, "be動詞と一般動詞", "「私は毎朝7時に起きます」を英語で？", "I get up at seven every morning.", "I gets up at seven.", "I getting up at seven.", "I am get up at seven.", 0),
    QU(Grade.J1, Subject.ENGLISH, "be動詞と一般動詞", "三人称単数現在の一般動詞の形は？", "原形", "-s形", "-ing形", "過去形", 1),
    QU(Grade.J1, Subject.ENGLISH, "be動詞と一般動詞", "「be動詞の仲間でないものは？」", "am", "run", "is", "are", 1, "runは一般動詞です。"),
    QU(Grade.J1, Subject.ENGLISH, "be動詞と一般動詞", "「She doesn't like math.」の意味は？", "彼女は数学が好きではない。", "彼女は数学が好きだ。", "彼女は数学を勉強する。", "彼女は数学を教える。", 0),
    QU(Grade.J1, Subject.ENGLISH, "be動詞と一般動詞", "「Do you play soccer?」の意味は？", "あなたはサッカーをするのですか。", "あなたはサッカーをしたのですか。", "あなたはサッカーをしているのですか。", "あなたはサッカーが好きですか。", 0),
    // --- 疑問詞・疑問文 ---
    QU(Grade.J1, Subject.ENGLISH, "疑問詞・疑問文", "「これは誰のペンですか？」を英語で言うと？", "Whose pen is this?", "Who pen is this?", "Whom pen is this?", "What pen is this?", 0),
    QU(Grade.J1, Subject.ENGLISH, "疑問詞・疑問文", "「どのくらい〜ですか？」を表す疑問詞句は？", "How long", "How many", "How much", "How old", 0),
    QU(Grade.J1, Subject.ENGLISH, "疑問詞・疑問文", "「How many books do you have?」の意味は？", "あなたは何冊の本を持っていますか。", "あなたはどの本を持っていますか。", "あなたはいつ本を読みますか。", "あなたはどこに本がありますか。", 0),
    QU(Grade.J1, Subject.ENGLISH, "疑問詞・疑問文", "「〜のいくら」を表す疑問詞句は？", "How much", "How many", "How often", "How long", 0),
    QU(Grade.J1, Subject.ENGLISH, "疑問詞・疑問文", "「What is your favorite subject?」の意味は？", "あなたの好きな教科は何ですか。", "あなたの教科は何ですか。", "あなたは何を教えますか。", "あなたの好きな時間は何ですか。", 0),
    // --- 助動詞 ---
    QU(Grade.J1, Subject.ENGLISH, "助動詞", "「must」の意味は？", "〜してもよい", "〜しなければならない", "〜したことがある", "〜するつもりだ", 1),
    QU(Grade.J1, Subject.ENGLISH, "助動詞", "「can」の意味は？", "〜しなければならない", "〜するつもりだ", "〜できる", "〜してはならない", 2),
    QU(Grade.J1, Subject.ENGLISH, "助動詞", "「may」の意味は？", "〜してもよい", "〜しなければならない", "〜できる", "〜したい", 0),
    QU(Grade.J1, Subject.ENGLISH, "助動詞", "「You mustn't smoke here.」の意味は？", "ここでタバコを吸ってはいけない。", "ここでタバコを吸わなければならない。", "ここでタバコを吸ってもよい。", "ここでタバコを吸うことができる。", 0),
    QU(Grade.J1, Subject.ENGLISH, "助動詞", "助動詞の後にくる動詞の形は？", "-ing形", "過去形", "原形", "-s形", 2),
    // --- 不定詞・動名詞 ---
    QU(Grade.J1, Subject.ENGLISH, "不定詞・動名詞", "「to + 動詞の原形」は何と呼ばれる？", "不定詞", "動名詞", "過去分詞", "現在分詞", 0),
    QU(Grade.J1, Subject.ENGLISH, "不定詞・動名詞", "「動詞 + ~ing」は何と呼ばれる？", "不定詞", "動名詞", "過去形", "命令形", 1),
    QU(Grade.J1, Subject.ENGLISH, "不定詞・動名詞", "「I want to go home.」の意味は？", "私は家に帰りたい。", "私は家に帰った。", "私は家に帰っている。", "私は家に帰るつもりだった。", 0),
    QU(Grade.J1, Subject.ENGLISH, "不定詞・動名詞", "「I like swimming.」の意味は？", "私は泳ぐのが好きだ。", "私は泳ぎたい。", "私は泳いだ。", "私は泳ぐつもりだ。", 0),
    QU(Grade.J1, Subject.ENGLISH, "不定詞・動名詞", "「〜すること」を目的語にするとき、英語ではどうするのが一般的？", "to不定詞と動名詞の両方が使える", "不定詞だけ使える", "動名詞だけ使える", "過去形を使う", 0),
    // ===== 中学2年 英語 =====
    // --- 受動態 ---
    QU(Grade.J2, Subject.ENGLISH, "受動態", "「This room is cleaned every day.」の意味は？", "この部屋は毎日掃除する。", "この部屋は毎日掃除される。", "この部屋を毎日掃除した。", "この部屋は掃除しなければならない。", 1),
    QU(Grade.J2, Subject.ENGLISH, "受動態", "「彼によって書かれた本」を英語で言うと？", "a book written by him", "a book writing by him", "a book writes by him", "a book wrote by him", 0),
    QU(Grade.J2, Subject.ENGLISH, "受動態", "受動態の文を能動態に戻すとき「by」の後にくるのは？", "目的語（動作をする人・物）", "主語", "形容詞", "副詞", 0),
    QU(Grade.J2, Subject.ENGLISH, "受動態", "「The letter was sent yesterday.」の意味は？", "手紙は昨日送った。", "手紙は昨日送られた。", "手紙は明日送る。", "手紙は送られるべきだ。", 1),
    QU(Grade.J2, Subject.ENGLISH, "受動態", "「〜される」を表すには？", "be動詞 + 過去分詞", "have + 過去分詞", "will + 動詞", "be + 動詞ing", 0),
    // --- 現在完了・進行形の比較 ---
    QU(Grade.J2, Subject.ENGLISH, "現在完了・進行形の比較", "「She has been studying for two hours.」の意味は？", "彼女は2時間勉強しているところだ。", "彼女は2時間勉強した。", "彼女は2時間後に勉強する。", "彼女は2時間勉強しなければならない。", 0),
    QU(Grade.J2, Subject.ENGLISH, "現在完了・進行形の比較", "「been」と「gone」の違いで正しいものは？", "どちらも同じ意味だ。", "been=行って戻った、gone=行ってまだいる", "been=未来、gone=過去", "関係ない。", 1),
    QU(Grade.J2, Subject.ENGLISH, "現在完了・進行形の比較", "現在完了進行形「have been + ~ing」は何を表す？", "動作の完了", "動作の継続・進行", "未来の予定", "過去の習慣", 1),
    QU(Grade.J2, Subject.ENGLISH, "現在完了・進行形の比較", "「I have lived here since 2010.」の「since」の意味は？", "〜から（時点）", "〜の間（期間）", "〜まで", "〜について", 0),
    QU(Grade.J2, Subject.ENGLISH, "現在完了・進行形の比較", "「for two years」と同じ意味になるのは？", "since two years", "for two years", "two years ago", "in two years", 1, "forは期間、sinceは起点を表します。"),
    // --- 関係代名詞入門 ---
    QU(Grade.J2, Subject.ENGLISH, "関係代名詞入門", "関係代名詞「who」の用法は？", "人を指す", "物を指す", "場所を指す", "時間を指す", 0),
    QU(Grade.J2, Subject.ENGLISH, "関係代名詞入門", "関係代名詞「which」の用法は？", "人を指す", "場所を指す", "物を指す", "理由を指す", 2),
    QU(Grade.J2, Subject.ENGLISH, "関係代名詞入門", "「The boy who is running is my friend.」の意味は？", "走っているその少年は私の友だちだ。", "走った少年は私の友だちだ。", "少年は友だちと走る。", "走っている友だちは少年だ。", 0),
    QU(Grade.J2, Subject.ENGLISH, "関係代名詞入門", "「the book which I bought」の意味は？", "私が買った本", "本を買った店", "本を読む人", "本を売る人", 0),
    QU(Grade.J2, Subject.ENGLISH, "関係代名詞入門", "関係代名詞が導く節を何という？", "関係節", "名詞節", "副詞節", "独立節", 0),
    // --- 比較・仮定 ---
    QU(Grade.J2, Subject.ENGLISH, "比較・仮定", "「as ~ as」はどんな意味を表す？", "〜より〜だ", "〜と同じくらい〜だ", "〜ほど〜ではない", "〜のために〜だ", 1),
    QU(Grade.J2, Subject.ENGLISH, "比較・仮定", "「not as tall as you」の意味は？", "あなたと同じくらい背が高い。", "あなたほど背が高くない。", "あなたより背が高い。", "あなたの背が高い。", 1),
    QU(Grade.J2, Subject.ENGLISH, "比較・仮定", "最上級「the ~est」の「the」はいつ必要？", "必ず必要", "前に名詞があるときは不要", "疑問文では不要", "否定文では不要", 0),
    QU(Grade.J2, Subject.ENGLISH, "比較・仮定", "「~ the more, ~ the merrier.」の文の意味は？", "多いほど良い。", "多いと楽しい。", "少ないほど良い。", "多くても少なくても同じだ。", 0),
    QU(Grade.J2, Subject.ENGLISH, "比較・仮定", "「I wish I were rich.」の意味は？", "私は金持ちだ。", "私は金持ちだった。", "もし金持ちなら。", "金持ちであればよいのに。", 3),
    // ===== 中学3年 英語 =====
    // --- 仮定法・発展文法 ---
    QU(Grade.J3, Subject.ENGLISH, "仮定法・発展文法", "「If I were you, I would study harder.」の意味は？", "私はあなたなので勉強します。", "もし私があなたならもっと勉強するのに。", "あなたが私なら勉強しました。", "勉強するつもりです。", 1),
    QU(Grade.J3, Subject.ENGLISH, "仮定法・発展文法", "仮定法で「もし〜なら」と言うときの「if」の後は？", "現在形", "過去形", "未来形", "命令形", 1),
    QU(Grade.J3, Subject.ENGLISH, "仮定法・発展文法", "「I wish I could fly.」の意味は？", "飛べるように願う。", "飛べた。", "飛ぶつもりだ。", "飛んだことがある。", 0),
    QU(Grade.J3, Subject.ENGLISH, "仮定法・発展文法", "「It's said that he is famous.」の意味は？", "彼は有名だと言った。", "彼が言ったのは有名だ。", "彼は有名になる。", "彼は有名だと言われている。", 3),
    QU(Grade.J3, Subject.ENGLISH, "仮定法・発展文法", "「If I had known, I would have helped.」の意味は？", "知っていたら助けたのに。", "知っているので助ける。", "知ったから助けた。", "知りたい。", 0),
    // --- 長文読解 ---
    QU(Grade.J3, Subject.ENGLISH, "長文読解", "長文の問題で「according to the passage」の意味は？", "段落によると", "本文によると", "質問によると", "要約によると", 1),
    QU(Grade.J3, Subject.ENGLISH, "長文読解", "長文の主題（main idea）をつかむには？", "最初と最後の文を読む", "細かい数字だけ探す", "難しい単語を全部調べる", "絵だけを見る", 0),
    QU(Grade.J3, Subject.ENGLISH, "長文読解", "「However」の役割は？", "例を示す", "対比・転換を示す", "結論をまとめる", "理由を示す", 1),
    QU(Grade.J3, Subject.ENGLISH, "長文読解", "指示語「it」が何を指すかを知るには？", "直前の名詞句を見る", "文の最後を見る", "見出しを見る", "脚注を見る", 0),
    QU(Grade.J3, Subject.ENGLISH, "長文読解", "「The writer thinks...」とあるとき「the writer」は？", "読者", "筆者", "登場人物", "翻訳者", 1),
    // --- 英作文・表現 ---
    QU(Grade.J3, Subject.ENGLISH, "英作文・表現", "「私は毎日英語を勉強します」を英語で言うと？", "I study English every day.", "I am study English every day.", "I studying English every day.", "I studied English every day.", 0),
    QU(Grade.J3, Subject.ENGLISH, "英作文・表現", "「彼は来年日本を訪れる予定です」を英語で言うと？", "He will visit Japan next year.", "He visits Japan next year.", "He visited Japan next year.", "He is visit Japan next year.", 0),
    QU(Grade.J3, Subject.ENGLISH, "英作文・表現", "「〜すべきだ」を表す表現は？", "must", "should", "can", "may", 1),
    QU(Grade.J3, Subject.ENGLISH, "英作文・表現", "「Could you open the window?」の意味は？", "窓を開けてもいいですか。", "窓を開けてください。", "窓を開けたことがありますか。", "窓を開けられますか。", 3, "丁寧な依頼の表現です。"),
    QU(Grade.J3, Subject.ENGLISH, "英作文・表現", "英作文で大切なのは？", "単語を暗記するだけ", "文法と語順を正しく使う", "長い単語を使う", "翻訳機に頼る", 1),
    // --- 英語表現・話し言葉 ---
    QU(Grade.J3, Subject.ENGLISH, "英語表現・話し言葉", "「すみません、もう一度言ってください」を英語で言うと？", "Sorry, could you say that again?", "Sorry, I say that again.", "Excuse me, what is that?", "Thank you, say again.", 0),
    QU(Grade.J3, Subject.ENGLISH, "英語表現・話し言葉", "「That's a good idea.」の意味は？", "それは悪い考えだ。", "それはいい考えだ。", "それは難しい考えだ。", "それは古い考えだ。", 1),
    QU(Grade.J3, Subject.ENGLISH, "英語表現・話し言葉", "「How about going to the movies?」の意味は？", "映画に行きませんか。", "映画を見たことがあるか。", "映画が好きですか。", "映画はどこですか。", 0),
    QU(Grade.J3, Subject.ENGLISH, "英語表現・話し言葉", "「Let me help you.」の意味は？", "手伝わせてください。", "手伝ってくれますか。", "手伝ったことがあります。", "手伝わなければならない。", 0),
    QU(Grade.J3, Subject.ENGLISH, "英語表現・話し言葉", "会話で相手に「〜はいかがですか」と提案するときの表現は？", "How about ~?", "What about it? only once", "May I ~?", "Must I ~?", 0)
)

package jp.studyreward.app.data

internal fun englishPresets(): List<QuestionEntity> = listOf(
    // ===== 小学1年 英語 =====
    Q(Grade.G1, Subject.ENGLISH, "「りんご」を英語で言うと？", "apple", "banana", "orange", "grape", 0),
    Q(Grade.G1, Subject.ENGLISH, "「ねこ」を英語で言うと？", "dog", "cat", "bird", "fish", 1),
    Q(Grade.G1, Subject.ENGLISH, "「1」を英語で言うと？", "one", "two", "three", "ten", 0),
    Q(Grade.G1, Subject.ENGLISH, "「おはよう」を英語で言うと？", "Good morning", "Good night", "Thank you", "Sorry", 0),
    Q(Grade.G1, Subject.ENGLISH, "「赤」を英語で言うと？", "red", "blue", "green", "yellow", 0),
    // ===== 小学2年 英語 =====
    Q(Grade.G2, Subject.ENGLISH, "「犬」を英語で言うと？", "cat", "dog", "pig", "cow", 1),
    Q(Grade.G2, Subject.ENGLISH, "「5」を英語で言うと？", "four", "five", "six", "fifty", 1),
    Q(Grade.G2, Subject.ENGLISH, "「本」を英語で言うと？", "book", "pen", "desk", "bag", 0),
    Q(Grade.G2, Subject.ENGLISH, "「ありがとう」を英語で言うと？", "Thank you", "Goodbye", "Hello", "Yes", 0),
    Q(Grade.G2, Subject.ENGLISH, "「青」を英語で言うと？", "red", "green", "blue", "black", 2),
    // ===== 小学3年 英語 =====
    Q(Grade.G3, Subject.ENGLISH, "「水」を英語で言うと？", "milk", "juice", "water", "tea", 2),
    Q(Grade.G3, Subject.ENGLISH, "「7」を英語で言うと？", "six", "seven", "seventy", "seventeen", 1),
    Q(Grade.G3, Subject.ENGLISH, "「学校」を英語で言うと？", "home", "park", "store", "school", 3),
    Q(Grade.G3, Subject.ENGLISH, "「さようなら」を英語で言うと？", "Hello", "Goodbye", "Please", "Sorry", 1),
    Q(Grade.G3, Subject.ENGLISH, "「鳥」を英語で言うと？", "bird", "fish", "horse", "rabbit", 0),
    // ===== 小学4年 英語 =====
    Q(Grade.G4, Subject.ENGLISH, "「8」を英語で言うと？", "eight", "eighteen", "eighty", "eleven", 0),
    Q(Grade.G4, Subject.ENGLISH, "「牛乳」を英語で言うと？", "water", "milk", "bread", "rice", 1),
    Q(Grade.G4, Subject.ENGLISH, "「友だち」を英語で言うと？", "friend", "teacher", "family", "brother", 0),
    Q(Grade.G4, Subject.ENGLISH, "「曜日」の英語で「月曜日」は？", "Monday", "Sunday", "Friday", "Tuesday", 0),
    Q(Grade.G4, Subject.ENGLISH, "「ペン」を英語で言うと？", "pencil", "pen", "book", "bag", 1),
    // ===== 小学5年 英語 =====
    Q(Grade.G5, Subject.ENGLISH, "「9」を英語で言うと？", "nineteen", "ninety", "nine", "nein", 2),
    Q(Grade.G5, Subject.ENGLISH, "「私は学生です」を英語で？", "I am a student.", "You are a student.", "He is a student.", "We are students.", 0),
    Q(Grade.G5, Subject.ENGLISH, "「10」を英語で言うと？", "ten", "eleven", "hundred", "tenth", 0),
    Q(Grade.G5, Subject.ENGLISH, "「野球」を英語で言うと？", "soccer", "baseball", "tennis", "swimming", 1),
    Q(Grade.G5, Subject.ENGLISH, "「母」を英語で言うと？", "father", "mother", "sister", "aunt", 1),
    // ===== 小学6年 英語 =====
    Q(Grade.G6, Subject.ENGLISH, "「彼は毎日学校へ行きます」を英語で？", "He goes to school every day.", "He go to school every day.", "He going to school.", "He went school.", 0),
    Q(Grade.G6, Subject.ENGLISH, "「昨日、私は公園で遊びました」を英語で？", "I played in the park yesterday.", "I play in the park yesterday.", "I plays park.", "I playing park.", 0),
    Q(Grade.G6, Subject.ENGLISH, "「be動詞」の仲間でないものは？", "run", "am", "is", "are", 0, "runは一般動詞です。"),
    Q(Grade.G6, Subject.ENGLISH, "「〜したことがある」を表す形は？", "have + 過去分詞", "will + 動詞", "be + 動詞ing", "did + 動詞", 0),
    Q(Grade.G6, Subject.ENGLISH, "「人々」を英語で言うと？", "person", "people", "peoples", "human", 1),
    // ===== 中学1年 英語 =====
    Q(Grade.J1, Subject.ENGLISH, "「私は毎朝7時に起きます」を英語で？", "I get up at seven every morning.", "I gets up at seven.", "I getting up at seven.", "I get up at seven yesterday.", 0),
    Q(Grade.J1, Subject.ENGLISH, "現在完了形の例は？", "I have lived here for ten years.", "I live here for ten years.", "I lived here tomorrow.", "I will live here.", 0),
    Q(Grade.J1, Subject.ENGLISH, "「more beautiful」の意味は？", "より美しい", "最も美しい", "美しくない", "美しかった", 0),
    Q(Grade.J1, Subject.ENGLISH, "「must」の意味は？", "〜しなければならない", "〜してもよい", "〜したい", "〜したことがある", 0),
    Q(Grade.J1, Subject.ENGLISH, "受動態「This book is written by him.」の意味は？", "この本は彼によって書かれた", "この本は彼が書く", "この本は彼に書かせる", "彼は本を書く", 0),
    // ===== 中学2年 英語 =====
    Q(Grade.J2, Subject.ENGLISH, "「If it rains, I will stay home.」の意味は？", "雨が降ったら家にいます", "雨が降るので家にいます", "雨が降ったから家にいました", "家にいて雨が降ります", 0),
    Q(Grade.J2, Subject.ENGLISH, "関係代名詞「who」の用法は？", "人を指す", "物を指す", "場所を指す", "時間を指す", 0),
    Q(Grade.J2, Subject.ENGLISH, "「I want to play tennis.」をtoo...toで言い換えると？", "I am too busy to play tennis.", "I am enough busy to play tennis.", "I can to play tennis.", "I want playing tennis.", 0),
    Q(Grade.J2, Subject.ENGLISH, "「been」と「gone」の違いで正しいものは？", "been=行って戻った、gone=行ってまだいる", "どちらも同じ", "been=未来、gone=過去", "関係ない", 0),
    Q(Grade.J2, Subject.ENGLISH, "現在完了進行形の例は？", "She has been studying for two hours.", "She studied for two hours.", "She is study now.", "She will study.", 0),
    // ===== 中学3年 英語 =====
    Q(Grade.J3, Subject.ENGLISH, "仮定法「If I were you, I would study harder.」の意味は？", "もし私があなたならもっと勉強するのに", "私はあなたなので勉強します", "あなたが私なら勉強しました", "勉強するつもりです", 0),
    Q(Grade.J3, Subject.ENGLISH, "「It's said that he is famous.」の意味は？", "彼は有名だと言われている", "彼は有名だと言った", "彼が言ったのは有名だ", "彼は有名になる", 0),
    Q(Grade.J3, Subject.ENGLISH, "比較級「This is the most interesting book.」は？", "最上級", "比較級", "原級", "未来形", 0),
    Q(Grade.J3, Subject.ENGLISH, "不定詞の副詞的用法の例は？", "I went to the store to buy milk.", "I like to read books.", "To read is fun.", "He is to go.", 0),
    Q(Grade.J3, Subject.ENGLISH, "「I had my hair cut.」の意味は？", "私は髪を切ってもらった", "私は髪を切った", "私は髪を切る", "髪が切れた", 0)
)

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

/**
 * Test class for ArgParser
 */
class ArgParserTest {

  // 第1章：準備（setUp）
  // テストが始まる前に、実験用の「偽物ファイル」を机に並べる作業
  @BeforeEach
  void setUp() throws java.io.IOException {
    // ① フォルダ作成：Files.createDirectories は「箱」を作る命令
    // 思考：完成したファイルの保存先（test_output）がないとエラーになるから先に作る。
    java.nio.file.Files.createDirectories(java.nio.file.Paths.get("test_output"));

    // ② CSV作成：Files.writeString は「メモ帳に書いて保存」する命令
    // 思考：名簿がないと読み込めない。1行目に見出し、2行目にSakuraさんのデータを入れる。
    // 文法：\n は「改行」の印。これがないと1行になっちゃう！
    java.nio.file.Files.writeString(java.nio.file.Paths.get("test.csv"), "first_name,email\nSakura,sakura@example.com");

    // ③ テンプレート作成：メールとレターの「ひな形」を用意
    // 思考：穴埋め用の合言葉 [[first_name]] を入れた偽物ファイルを作る。
    java.nio.file.Files.writeString(java.nio.file.Paths.get("template.txt"), "Hi [[first_name]]!");
    java.nio.file.Files.writeString(java.nio.file.Paths.get("letter_template.txt"), "Dear [[first_name]], this is a letter.");
  }

  //【第2章：合格判定のテスト（isValid）】
  @Test
  void isValid() {
    // 思考：メールとレター「両方」の注文が入った時に、司令塔が「OK！」と言うか試す。
    // 文法：String[] args は、ターミナルで打ち込む言葉の「リスト（配列）」。
    String[] args = {
        "--email", "--email-template", "template.txt",
        "--letter", "--letter-template", "letter_template.txt",
        "--csv-file", "test.csv",
        "--output-dir", "test_output"
    };

    // 実行：新しい ArgParser を作って、注文書（args）を渡す。
    ArgParser parser = new ArgParser(args);

    // 検証：assertTrue は「絶対 true だよね？」と審判に聞く命令。
    // 思考：全データが揃っているから、parser.IsValid() は true を返すはず！
    assertTrue(parser.IsValid(), "True");
  }

  //第3章：データが正しく取れるか（Getterのテスト）

  @Test
  void getHeader() {
    // 思考：CSVの1列目の名前（見出し）を、ちゃんと「first_name」だと覚えたかな？
    String[] args = {"--csv-file", "test.csv", "--output-dir", "test_output"};
    ArgParser parser = new ArgParser(args);

    // 文法：assertEquals(期待する値, 実際の結果) は「答え合わせ」の命令。
    // getHeader().get(0) は「見出しリストの0番目（1つ目）」をちょうだい、という意味。
    assertEquals("first_name", parser.getHeader().get(0));
  }

  @Test
  void getNumberOfRows() {
    // 思考：CSVには「Sakuraさん」の1人分しかデータを入れていない。
    // ArgParserは「見出しを除いたデータの行数」を数えるはず。
    String[] args = {"--csv-file", "test.csv", "--output-dir", "test_output"};
    ArgParser parser = new ArgParser(args);

    // 期待する答えは「1」。もし 2 だったら見出しまで数えちゃってるバグ！
    assertEquals(1, parser.getNumberOfRows());
  }

  @Test
  void getRow() {
    // 思考：名簿の1番目の人の、1番目のデータは「Sakura」になっているはず。
    String[] args = {"--csv-file", "test.csv", "--output-dir", "test_output"};
    ArgParser parser = new ArgParser(args);

    // 文法：getRow(0).get(0) は「0行目の、0番目のデータ」を取り出す。
    assertEquals("Sakura", parser.getRow(0).get(0));
  }
}
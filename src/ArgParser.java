// CSVを賢く読み込むための外部ライブラリ
//Java標準の機能だけだと、住所の中のカンマを正しく扱えない。外部のプロが作ったCSV専用の道具箱を借りてくる
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

// 2. ファイルを読み書きするための基本セット（Java標準の道具）
//パソコンの中にある実際のファイル（.csv や .txt）にアクセスするための**『手』や『目』**が必要だね。
// それを持ってくるよ
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// 3. データを整理して保存するための入れ物（コレクション）
//読み込んだデータをバラバラにして、きれいに並べておくためのリストが必要だ。ArrayList という棚を持ってきて
//リストという概念（インターフェース）」、ArrayList は「実際にデータを入れる具体的な箱
import java.util.ArrayList;
import java.util.List;

/**
 * ArgParser class analyze the arguments passed and check if the arguments are right data
 * Also, read CSV file and store the data
 */
//takes raw strings from the command line and converts them into organized data structures
//that the program can easily use
public class ArgParser {
  //プログラムが作業中にずっと覚えておくべき情報を入れる「箱」
  //フィールド（クラスが保持するデータ）
  //メールを作るかどうかの『フラグ（旗）』
  //デフォルトは false（作らない）ですが、引数に --email があれば true にひっくり返ります
  private boolean generate_email = false;
  private String email_template = "";
  private boolean generate_letter = false;
  private String letter_template = "";
  private boolean is_valid = true;
  private String output_dir = ""; // 完成したファイルの「届け先住所」を覚える箱

  // 顧客データを保持する二次元リスト(表全体）
  private ArrayList<ArrayList<String>> rows = new ArrayList<>();
  // CSVの1行目（見出し）を保持するリスト
  private ArrayList<String> header = new ArrayList<>();

  /**
   * Constructor：Analyze the arguments passed from the command line and set the data
   * @param args Argument list that are passed (--email, --letter etc)
   */
  //コンストラクタ
  //プログラムが起動した瞬間、引数（args）を左から右へチェック
  //Main から渡された args（注文書の束）を、インデックス i を使って左から右へ一つずつスキャン
  //while ループ: 状況に応じて進む歩数変える　i++ や i+=2
  public ArgParser(String[] args) {
    int i = 0;
    while (i < args.length) {
      //リストの i 番目にある具体的な言葉を取り出す
      String arg = args[i];

      // メール生成スイッチの確認
      //.equals(): 文字列を比較する時は == ではなくこれ
      if (arg.equals("--email")) {
        this.generate_email = true;
        i += 1;
        // continue: 「今の言葉の処理は終わり！ループの先頭に戻って次の言葉を見て！
        continue;
      }
      // 手紙生成スイッチの確認
      if (arg.equals("--letter")) {
        this.generate_letter = true;
        i += 1;
        continue;
      }
      // メールテンプレートの読み込み
      //--csv-file が来た！これの次は『ファイル名』が来るはずだよね。だから命令とファイル名の2つセットで処理
      // 解析は専門の部屋（parseCSV）に任せて、指を2つ分（i+=2）一気に進めよう
      if (arg.equals("--email-template") && i + 1 < args.length) {
        try {
          //--email-template という合言葉を見つけたら、**そのすぐ隣（i+1）**にあるのがファイル名
          //Files.readString でファイルの中身を読み込んで email_template という箱に保存
          this.email_template = Files.readString(Paths.get(args[i + 1]));
        } catch (IOException ex) {
          this.is_valid = false;
          break;
        }
        i += 2;
        continue;
      }
      // 手紙テンプレートの読み込み
      if (arg.equals("--letter-template") && i + 1 < args.length) {
        try {
          this.letter_template = Files.readString(Paths.get(args[i + 1]));
        } catch (IOException ex) {
          this.is_valid = false;
          break;
        }
        i += 2;
        continue;
      }
      // 出力先フォルダの確認
      if (arg.equals("--output-dir") && i + 1 < args.length) {
        Path output_path = Paths.get(args[i + 1]);
        if (Files.isDirectory(output_path)) {
          this.output_dir = output_path.toString();
        } else {
          this.is_valid = false;
          break;
        }
        i += 2;
        continue;
      }
      // CSVファイルの解析（専用メソッドを呼び出す）
      if (arg.equals("--csv-file") && i + 1 < args.length) {
        parseCSV(args[i + 1]);
        i += 2;
        continue;
      }

      // 未定義の引数があった場合は無効とする
      this.is_valid = false;
      break;
    }
  }

  /**
   * Analyze CSV file and holds two data, for header, rows of data.
   * CSV libray is used
   * * @param filePath CSV file path
   */
  //CSV 解析担当
  private void parseCSV(String filePath) {
    //OpenCSV という外部ライブラリを使う
    //FileReader はJava標準の道具で、テキストファイルを1文字ずつ読み込む役割
    //OpenCSV の力を使って、ちゃんとした『表』の形に整えて取り出す
    try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
      // 全データをリストとして一括読み込み
      //吸い込んだデータを、プログラムが使いやすい形に整理するよ。rowi（行番号）が 0番目（最初）なら『見出し（header）』
      //の棚へ。それ以外なら『顧客データ（rows）』の棚へ振り分け
      List<String[]> allData = reader.readAll();
      for (int rowi = 0; rowi < allData.size(); rowi++) {
        //リストからデータを取り出すときは、必ず .get() を使うのがルール

        //データを1行分だけ取り出すString[]
        String[] line = allData.get(rowi);
        //new ArrayList<>() は、メモリの中に新しい空の棚を1つ設置する命令（インスタンス化）
        //後でデータを加工したり、見出し（header）として使いやすくしたりするため
        ArrayList<String> row = new ArrayList<>();

        // 配列（String[]）から ArrayList に詰め替える
        for (String item : line) {
          if (!item.isBlank()) {
            row.add(item);
          }
        }

        // If row is empty, skip it.
        if (row.isEmpty()) {
          continue;
        }

        // 0行目は見出し、それ以外はデータ行として保存
        if (rowi == 0) {
          this.header = row;
        } else {
          this.rows.add(row);
        }
      }
    } catch (IOException | CsvException e) {
      // ファイル読み込み失敗時
      this.is_valid = false;
    }
  }

  /**
   * Check if the right arguments are passed and if the result of reading a file is vaid
   * @return return true if the argument is valid
   */
  public boolean IsValid() {
    if (!this.is_valid) return false;
    if (this.generate_email && this.email_template.isEmpty()) {
      System.out.println("Email template is not provided");
      return false;
    }
    if (this.generate_letter && this.letter_template.isEmpty()) {
      System.out.println("Letter template is not provided");
      return false;
    }
    if (this.output_dir.isEmpty()) {
      System.out.println("Output directory is not provided");
      return false;
    }
    if (this.header.isEmpty()) {
      System.out.println("CSV is invalid");
      return false;
    }
    return true;
  }

  //外部からデータを取得するための窓口（Getter）
  public boolean generateEmail() {
    return this.generate_email;
  }
  public boolean generateLetter() {
    return this.generate_letter;
  }
  public ArrayList<String> getHeader() {
    return this.header;
  }
  public String getEmailTemplate() {
    return this.email_template;
  }
  public String getLetterTemplate() {
    return this.letter_template;
  }
  public String getOutputDir() {
    return this.output_dir;
  }
  public int getNumberOfRows() {
    return this.rows.size();
  }
  public ArrayList<String> getRow(int index) {
    return this.rows.get(index);
  }
}

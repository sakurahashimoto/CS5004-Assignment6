import java.util.ArrayList;
import java.util.Dictionary;
import java.util.HashMap;
import java.util.List;

//クラスの候補
//CSVファイル  → データを読み込む機能が必要。
//テンプレート（ひな形）  → 穴埋めをする機能が必要。
//コマンドライン引数  → 命令を解釈する機能が必要。

//メソッド（命令）の候補
//解析する（Parse）  → 引数が正しいか調べる。
//生成する（Generate）  → ファイルを書き出す。

//課題：「引数が不正ならエラーを出せ」 と「テンプレートの穴埋めをせよ」
//ステップ1：注文（引数）を受け取る　if (arg.equals("--csv-file"))
//ステップ2：データを「入れ物」に整理する　名前やメールなどを番号で管理できる HashMap や ArrayList
//ステップ3：穴埋め（置換）をする　[[first_name]]をリストにある名前に変える

//Main: Starts the application.（入り口）
//ArgParser: Parsing command-line arguments and loading CSV data.（注文受付とデータ整理）
//TemplateGenerator: Handles the core logic of replacing placeholders and saving files

/**
 * CSV automatic print system
 */
public class Main {

  /**
   * Main method
   * @param args takes arguments from command line (--csv-file, --email-template etc)
   */
  public static void main(String[] args) {
    //pass arguments to TemplateGenerator and start
    TemplateGenerator generator = new TemplateGenerator(args);
//    HashMap<Integer, String> template_params = new HashMap<>();
//    template_params.put(0, "[[name]]");
//    template_params.put(1, "[[email]]");
//    ArrayList<String> values = new ArrayList<>();
//    values.add("Kent");
//    values.add("blah@gmail.com");
//
//    String test = "Hi I'm [[name]]. I have a really cool email its [[email]]";
//    System.out.println(test);
//    for (int i = 0; i < values.size(); i++) {
//      test = test.replace(template_params.get(i), values.get(i));
//    }
//    System.out.println(test);
  }
}

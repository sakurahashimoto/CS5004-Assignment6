import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.ArrayList;


//CSV　を読んで穴埋めをして保存

public class TemplateGenerator {
  TemplateGenerator(String[] args) {
    ArgParser parser = new ArgParser(args);
    if (!parser.IsValid()) {
      return;
    }

    // For each row
    //  make new copy of template to work on
    //  for each item in each row
    //    lookup header_name based on index (header.get(0))
    //    replace every instances of [[header_name]] in the template
    //   write formatted template to file

    //header を取得
    ArrayList<String> header = parser.getHeader();

    for (int rowNumber = 0; rowNumber < parser.getNumberOfRows(); rowNumber++) {
      String emailTemplate = parser.getEmailTemplate();
      String letterTemplate = parser.getLetterTemplate();
      ArrayList<String> row = parser.getRow(rowNumber);
      //まずCSVの1行目（名前、メールなどの見出し）を名札として覚える。次に、顧客の数だけ、同じ穴埋め作業を繰り返すぞ

      for (int columNum = 0; columNum < row.size(); columNum++) {
        String headerName = header.get(columNum);
        String to_replace = String.format("[[%s]]", headerName);
        if (parser.generateEmail()) {
          emailTemplate = emailTemplate.replace(to_replace, row.get(columNum));
        }
        if (parser.generateLetter()) {
          letterTemplate = letterTemplate.replace(to_replace, row.get(columNum));
        }
      }
      if (parser.generateEmail()) {
        // ① 保存する「場所」と「名前」を組み立てる
        String fileName = row.get(0).toLowerCase() + "_" + row.get(1).toLowerCase() + "_email.txt";
        Path filePath = Paths.get(parser.getOutputDir(), fileName);
        // ② 実際にファイルに書き込む
        try {
          Files.writeString(filePath, emailTemplate);
        } catch (IOException e) {
          System.out.println("[ERROR] failed to save email" + fileName);
        }

      }
      if (parser.generateLetter()) {
        // ① 保存する「名前」を決める（苗字_名前_letter.txt）
        String fileName = row.get(0).toLowerCase() + "_" + row.get(1).toLowerCase() + "_letter.txt";
        // ② 保存する「場所（住所）」を作る
        Path filePath = Paths.get(parser.getOutputDir(), fileName);
        // ③ 実際にファイルに書き込む（保存！）
        try {
          Files.writeString(filePath, letterTemplate);
        } catch (IOException e) {
          System.out.println("[ERROR] failed to save letter: " + fileName);
        }
      }
    }
  }
  }



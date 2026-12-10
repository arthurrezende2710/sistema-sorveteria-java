import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class CsvUtil {
  static String linha(String... campos){return Arrays.stream(campos).map(s->"\""+s.replace("\"","\"\"")+"\"").collect(Collectors.joining(";"));}
  static List<String> lerLinha(String linha){List<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean quoted=false;
    for(int i=0;i<linha.length();i++){char c=linha.charAt(i);if(c=='"'){if(quoted&&i+1<linha.length()&&linha.charAt(i+1)=='"'){b.append('"');i++;}else quoted=!quoted;}else if(c==';'&&!quoted){out.add(b.toString());b.setLength(0);}else b.append(c);}
    if(quoted)throw new IllegalArgumentException("CSV malformado");out.add(b.toString());return out;}
}

package offlinetranslator;
import com.google.gson.Gson; import com.google.gson.reflect.TypeToken; import java.io.*; import java.lang.reflect.Type; import java.nio.charset.StandardCharsets; import java.util.*;
public class DictionaryLoader {
 public static List<DictionaryEntry> load(){
  try(InputStream in=DictionaryLoader.class.getResourceAsStream("/dictionary.json")){
   if(in==null) throw new IOException("dictionary.json was not found in resources.");
   Type type=new TypeToken<List<DictionaryEntry>>(){}.getType();
   List<DictionaryEntry> entries=new Gson().fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),type);
   return entries==null?new ArrayList<>():entries;
  }catch(Exception ex){throw new RuntimeException("Unable to load dictionary: "+ex.getMessage(),ex);}
 }
}
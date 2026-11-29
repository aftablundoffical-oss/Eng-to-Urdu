package offlinetranslator;
public class DictionaryEntry {
 private String english, urdu, type, example;
 public DictionaryEntry(String english,String urdu,String type,String example){this.english=english;this.urdu=urdu;this.type=type;this.example=example;}
 public String getEnglish(){return english;} public String getUrdu(){return urdu;} public String getType(){return type;} public String getExample(){return example;}
}
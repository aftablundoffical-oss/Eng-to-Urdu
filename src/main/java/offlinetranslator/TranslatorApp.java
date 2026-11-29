package offlinetranslator;
import javafx.application.Application; import javafx.collections.*; import javafx.geometry.*; import javafx.scene.Scene; import javafx.scene.control.*; import javafx.scene.input.*; import javafx.scene.layout.*; import javafx.scene.paint.Color; import javafx.scene.text.*; import javafx.stage.Stage; import java.util.*; import java.util.stream.*;
public class TranslatorApp extends Application {
 private List<DictionaryEntry> entries; private Set<String> favorites=new LinkedHashSet<>(); private ObservableList<String> history=FXCollections.observableArrayList(); private boolean dark=true;
 private TextField search; private Label urdu,type,example,status; private VBox resultCard; private ListView<String> historyList,favList; private Button favButton; private DictionaryEntry current;
 public void start(Stage stage){
  try{entries=DictionaryLoader.load();}catch(Exception ex){entries=new ArrayList<>();}
  stage.setTitle("Lexi • English to Urdu"); stage.setMinWidth(800);stage.setMinHeight(650);
  BorderPane root=new BorderPane(); root.setPadding(new Insets(24)); root.setTop(header(stage)); root.setCenter(mainContent()); root.setBottom(footer());
  Scene scene=new Scene(root,1000,720); applyTheme(scene,root);
  stage.setScene(scene);stage.show(); search.requestFocus();
 }
 private VBox header(Stage stage){
  Label brand=new Label("LEXI");brand.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#60a5fa;");
  Label subtitle=new Label("English → Urdu offline dictionary");subtitle.setStyle("-fx-font-size:13px;");
  VBox labels=new VBox(3,brand,subtitle); HBox header=new HBox(12,labels);header.setAlignment(Pos.CENTER_LEFT);
  Region spacer=new Region();HBox.setHgrow(spacer,Priority.ALWAYS);
  Button theme=new Button("☼ / ☾");theme.setOnAction(e->{dark=!dark;applyTheme(stage.getScene(),(BorderPane)stage.getScene().getRoot());});
  Button clear=new Button("Clear history");clear.setOnAction(e->{history.clear();});
  header.getChildren().addAll(spacer,theme);header.setPadding(new Insets(0,0,22,0));return new VBox(header);
 }
 private VBox mainContent(){
  search=new TextField();search.setPromptText("Type an English word (press Enter)…");search.setPrefHeight(48);search.setStyle("-fx-font-size:16px;");
  Button go=new Button("Search");go.setDefaultButton(true);go.setOnAction(e->translate());search.setOnAction(e->translate());
  Button reset=new Button("Reset");reset.setOnAction(e->{search.clear();clearResult();});
  HBox controls=new HBox(10,search,go,reset);controls.setAlignment(Pos.CENTER);HBox.setHgrow(search,Priority.ALWAYS);
  resultCard=new VBox(12);resultCard.setPadding(new Insets(22));resultCard.setMinHeight(240);resultCard.setStyle(cardStyle());
  Label rtitle=new Label("TRANSLATION");rtitle.setStyle("-fx-font-size:12px;-fx-font-weight:bold;-fx-letter-spacing:1px;");
  urdu=new Label("Your Urdu translation will appear here");urdu.setWrapText(true);urdu.setTextAlignment(TextAlignment.RIGHT);urdu.setStyle("-fx-font-size:34px;");
  type=new Label("Word type: —");type.setStyle("-fx-font-size:14px;");
  example=new Label("Example sentence: —");example.setWrapText(true);example.setStyle("-fx-font-size:15px;");
  favButton=new Button("☆ Add to favorites");favButton.setOnAction(e->toggleFavorite());
  Button copy=new Button("Copy Urdu");copy.setOnAction(e->{if(current!=null){ClipboardContent c=new ClipboardContent();c.putString(current.getUrdu());Clipboard.getSystemClipboard().setContent(c);status.setText("Copied translation to clipboard.");}});
  HBox actions=new HBox(10,favButton,copy);resultCard.getChildren().addAll(rtitle,urdu,type,example,actions);
  Label favHeading=new Label("★ FAVORITES");favHeading.setStyle("-fx-font-size:13px;-fx-font-weight:bold;");
  favList=new ListView<>();favList.setPrefHeight(135);favList.setItems(FXCollections.observableArrayList());favList.setPlaceholder(new Label("No favorites yet"));
  favList.setOnMouseClicked(e->{if(e.getClickCount()==2&&favList.getSelectionModel().getSelectedItem()!=null)search.setText(favList.getSelectionModel().getSelectedItem());translate();});
  Label histHeading=new Label("RECENT SEARCHES");histHeading.setStyle("-fx-font-size:13px;-fx-font-weight:bold;");
  historyList=new ListView<>(history);historyList.setPrefHeight(130);historyList.setOnMouseClicked(e->{if(e.getClickCount()==2&&historyList.getSelectionModel().getSelectedItem()!=null){search.setText(historyList.getSelectionModel().getSelectedItem());translate();}});
  VBox side=new VBox(10,favHeading,favList,histHeading,historyList);side.setPrefWidth(230);
  HBox content=new HBox(18,resultCard,side);HBox.setHgrow(resultCard,Priority.ALWAYS);
  status=new Label(entries.size()+" words loaded • search works offline");status.setStyle("-fx-font-size:12px;");
  VBox main=new VBox(18,controls,content,status);main.setPadding(new Insets(12,0,12,0));return main;
 }
 private HBox footer(){Label l=new Label("LEXI Dictionary  •  Local JSON database  •  No internet required");l.setStyle("-fx-font-size:11px;");HBox b=new HBox(l);b.setAlignment(Pos.CENTER);b.setPadding(new Insets(18,0,0,0));return b;}
 private void translate(){
  String q=search.getText().trim();if(q.isEmpty()){status.setText("Enter a word to search.");return;}
  current=entries.stream().filter(x->x.getEnglish()!=null&&x.getEnglish().equalsIgnoreCase(q)).findFirst().orElse(null);
  if(current==null){urdu.setText("Translation not found");type.setText("Word type: —");example.setText("Try another word or spelling.");favButton.setText("☆ Add to favorites");status.setText("No exact match for “"+q+"”.");return;}
  urdu.setText(current.getUrdu());type.setText("Word type: "+safe(current.getType()));example.setText("Example: "+safe(current.getExample()));
  favButton.setText(favorites.contains(current.getEnglish())?"★ Remove favorite":"☆ Add to favorites");
  if(!history.contains(current.getEnglish()))history.add(0,current.getEnglish());while(history.size()>10)history.remove(history.size()-1);
  status.setText("Found • "+entries.size()+" words in dictionary");
 }
 private void toggleFavorite(){if(current==null)return;String w=current.getEnglish();if(favorites.contains(w)){favorites.remove(w);favButton.setText("☆ Add to favorites");status.setText("Removed "+w+" from favorites.");}else{favorites.add(w);favButton.setText("★ Remove favorite");status.setText("Added "+w+" to favorites.");}if(favList!=null)favList.setItems(FXCollections.observableArrayList(favorites));}
 private void clearResult(){current=null;urdu.setText("Your Urdu translation will appear here");type.setText("Word type: —");example.setText("Example sentence: —");favButton.setText("☆ Add to favorites");}
 private String safe(String s){return s==null||s.isBlank()?"—":s;}
 private String cardStyle(){return "-fx-background-radius:18;-fx-border-radius:18;-fx-border-width:1;-fx-border-color:#64748b;";}
 private void applyTheme(Scene scene,BorderPane root){
  String bg=dark?"#0f172a":"#f1f5f9",fg=dark?"#e2e8f0":"#0f172a",panel=dark?"#1e293b":"#ffffff";
  root.setStyle("-fx-background-color:"+bg+";");resultCard.setStyle(cardStyle()+"-fx-background-color:"+panel+";");
  root.lookupAll("*").forEach(n->{if(n instanceof Label l && !l.equals(urdu)){l.setTextFill(Color.web(fg));}});
  search.setStyle("-fx-font-size:16px;-fx-background-color:"+panel+";-fx-text-fill:"+fg+";-fx-prompt-text-fill:#94a3b8;-fx-background-radius:12;");
 }
 public static void main(String[] args){launch(args);}
}
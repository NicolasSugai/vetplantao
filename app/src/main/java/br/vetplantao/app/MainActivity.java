package br.vetplantao.app;
import android.app.*;import android.content.*;import android.database.*;import android.database.sqlite.*;
import android.graphics.*;import android.graphics.drawable.*;import android.net.Uri;import android.os.*;
import android.provider.MediaStore;import android.text.InputType;import android.util.Base64;
import android.view.*;import android.widget.*;
import org.json.*;
import java.io.*;import java.nio.charset.StandardCharsets;import java.security.SecureRandom;
import java.text.SimpleDateFormat;import java.util.*;
import javax.crypto.*;import javax.crypto.spec.*;

public class MainActivity extends Activity{
 Db db;LinearLayout root;String fotoTemp="";String aba="internado";String busca="";
 static final int TEAL=0xFF0F766E,TEALD=0xFF115E59,BG=0xFFFAFAF9,CARD=0xFFFFFFFF,INK=0xFF1C1E1D,
  MUT=0xFF6B7280,RED=0xFFB42318,AMB=0xFFB54708,GRN=0xFF067647,MINT=0xFFEFF4F3,PEACH=0xFFFEF3E2,LINE=0xFFE4E7E5;
 static final String[] CHECK={"Identificação e pulseira conferidas","Peso aferido e registrado",
  "Acesso venoso pérvio / cateter fixado","Sinais vitais iniciais (FC, FR, T°, mucosas, TPC)",
  "Glicemia aferida","Fluidoterapia instalada e taxa conferida","Medicações prescritas e horários lançados",
  "Exames solicitados/coletados","Baia identificada (nome + tutor)","Tutor orientado e telefone confirmado",
  "Alergias perguntadas e registradas","Jejum/alimentação definidos"};

 public void onCreate(Bundle b){super.onCreate(b);db=new Db(this);db.seed();
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
  getWindow().setStatusBarColor(0xFFFAFAF9);getWindow().setNavigationBarColor(0xFFFAFAF9);
  getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  ScrollView sv=new ScrollView(this);sv.setFillViewport(true);
  root=new LinearLayout(this);root.setOrientation(1);
  root.setPadding(dp(20),dp(20),dp(20),dp(40));root.setBackgroundColor(BG);
  sv.addView(root);setContentView(sv);reagendarTudo();telaPacientes();}

 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 GradientDrawable round(int cor,int r){GradientDrawable g=new GradientDrawable();g.setColor(cor);g.setCornerRadius(dp(r));return g;}
 GradientDrawable roundStroke(int cor,int r,int stroke){GradientDrawable g=round(cor,r);g.setStroke(dp(1),stroke);return g;}
 TextView tv(String s,int sz,int cor,boolean bold){TextView t=new TextView(this);t.setText(s==null?"":s);
  t.setTextSize(sz);t.setTextColor(cor);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
  t.setPadding(0,dp(2),0,dp(2));t.setLineSpacing(0,1.15f);return t;}
 Button btn(String s,int cor){Button b=new Button(this);b.setText(s);b.setTextColor(0xFFFFFFFF);
  b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setAllCaps(false);
  b.setBackground(round(cor,10));b.setPadding(dp(16),0,dp(16),0);b.setStateListAnimator(null);b.setElevation(0);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(50));p.setMargins(0,dp(5),0,dp(5));
  b.setLayoutParams(p);return b;}
 Button btnGhost(String s){Button b=btn(s,CARD);b.setTextColor(INK);b.setBackground(roundStroke(CARD,10,LINE));return b;}
 LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);
  c.setBackground(roundStroke(CARD,12,LINE));c.setElevation(0);c.setPadding(dp(16),dp(14),dp(16),dp(14));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(6));
  c.setLayoutParams(p);root.addView(c);return c;}
 LinearLayout cardIn(LinearLayout pai,int cor){LinearLayout c=new LinearLayout(this);c.setOrientation(1);
  c.setBackground(roundStroke(cor,10,LINE));c.setPadding(dp(14),dp(10),dp(14),dp(10));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(5),0,dp(5));
  c.setLayoutParams(p);pai.addView(c);return c;}
 void header(String titulo,String sub){LinearLayout h=new LinearLayout(this);h.setOrientation(1);
  h.setPadding(dp(2),dp(6),dp(2),dp(14));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(6));h.setLayoutParams(p);
  TextView tt=tv(titulo,24,INK,true);tt.setLetterSpacing(-0.01f);h.addView(tt);
  if(sub!=null&&!sub.isEmpty())h.addView(tv(sub,14,MUT,false));
  root.addView(h);
  View div=new View(this);div.setBackgroundColor(LINE);
  div.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(1)));root.addView(div);}
 void secao(String s){TextView t=tv(s.toUpperCase(),12,MUT,true);t.setLetterSpacing(0.08f);t.setPadding(dp(2),dp(22),0,dp(6));root.addView(t);}
 EditText campo(LinearLayout pai,String label,String hint,String valor,boolean numero){
  pai.addView(tv(label,13,MUT,true));
  EditText e=new EditText(this);e.setHint(hint);e.setText(valor==null?"":valor);e.setTextSize(16);
  e.setTextColor(INK);e.setHintTextColor(0xFF9CA3AF);e.setBackground(roundStroke(CARD,10,LINE));
  e.setPadding(dp(14),dp(12),dp(14),dp(12));e.setSingleLine(false);
  if(numero)e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(2),0,dp(10));
  e.setLayoutParams(p);pai.addView(e);return e;}
 AutoCompleteTextView campoAuto(LinearLayout pai,String label,String hint,String valor,List<String> opcoes){
  pai.addView(tv(label,13,MUT,true));
  AutoCompleteTextView e=new AutoCompleteTextView(this);e.setHint(hint);e.setText(valor==null?"":valor);
  e.setTextSize(16);e.setTextColor(INK);e.setHintTextColor(0xFF9CA3AF);
  e.setBackground(roundStroke(CARD,10,LINE));e.setPadding(dp(14),dp(12),dp(14),dp(12));
  e.setThreshold(0);e.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_dropdown_item_1line,opcoes));
  e.setOnFocusChangeListener((v,f)->{if(f)e.showDropDown();});
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(2),0,dp(10));
  e.setLayoutParams(p);pai.addView(e);return e;}
 Spinner seletor(LinearLayout pai,String label,String[] opcoes,int sel){
  pai.addView(tv(label,13,MUT,true));
  LinearLayout box=new LinearLayout(this);box.setBackground(roundStroke(CARD,10,LINE));
  box.setPadding(dp(8),dp(4),dp(8),dp(4));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(2),0,dp(10));box.setLayoutParams(p);
  Spinner sp=new Spinner(this);sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,opcoes));
  if(sel>=0&&sel<opcoes.length)sp.setSelection(sel);
  sp.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(48)));box.addView(sp);pai.addView(box);return sp;}
 TextView chip(String s,int bg,int fg){TextView t=tv(s,12,fg,true);t.setBackground(round(bg,6));
  t.setPadding(dp(10),dp(5),dp(10),dp(5));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.setMargins(0,dp(3),dp(6),dp(3));
  t.setLayoutParams(p);return t;}
 String fmt(long ts){return ts<=0?"—":new SimpleDateFormat("dd/MM HH:mm",new Locale("pt","BR")).format(new Date(ts));}
 String hora(long ts){return new SimpleDateFormat("HH:mm",new Locale("pt","BR")).format(new Date(ts));}
 double num(String s){try{return Double.parseDouble(s.trim().replace(",","."));}catch(Exception e){return 0;}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 String col(Cursor c,String n){int i=c.getColumnIndex(n);return i<0||c.isNull(i)?"":c.getString(i);}
 long colL(Cursor c,String n){int i=c.getColumnIndex(n);return i<0||c.isNull(i)?0:c.getLong(i);}
 int colI(Cursor c,String n){int i=c.getColumnIndex(n);return i<0||c.isNull(i)?0:c.getInt(i);}

 List<String> catalogo(String tipo){List<String> l=new ArrayList<>();
  Cursor c=db.getReadableDatabase().rawQuery("SELECT nome FROM catalogo WHERE tipo=? ORDER BY nome",new String[]{tipo});
  while(c.moveToNext())l.add(c.getString(0));c.close();return l;}
 List<String> racasDe(String especie){List<String> l=new ArrayList<>();
  Cursor c=db.getReadableDatabase().rawQuery("SELECT nome FROM catalogo WHERE tipo='raca' AND (extra=? OR extra='') ORDER BY nome",new String[]{especie});
  while(c.moveToNext())l.add(c.getString(0));c.close();return l;}
 void salvarCatalogo(String tipo,String nome,String extra){
  if(nome==null||nome.trim().isEmpty())return;
  ContentValues cv=new ContentValues();cv.put("tipo",tipo);cv.put("nome",nome.trim());cv.put("extra",extra==null?"":extra);
  db.getWritableDatabase().insertWithOnConflict("catalogo",null,cv,SQLiteDatabase.CONFLICT_IGNORE);}

 // ---------------- lista / abas ----------------
 void telaPacientes(){root.removeAllViews();
  header("VetPlantão","Internação • "+fmt(System.currentTimeMillis()));
  LinearLayout abas=new LinearLayout(this);abas.setOrientation(0);
  for(String[] a:new String[][]{{"internado","Internados"},{"alta","Altas"}}){
   Button b=aba.equals(a[0])?btn(a[1],TEAL):btnGhost(a[1]);
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(46),1);p.setMargins(dp(3),dp(10),dp(3),dp(6));
   b.setLayoutParams(p);final String v=a[0];
   b.setOnClickListener(x->{aba=v;telaPacientes();});abas.addView(b);}
  root.addView(abas);
  LinearLayout kBusca=card();
  EditText b=campo(kBusca,"Buscar","Nome, baia, tutor ou espécie",busca,false);
  Button bb=btnGhost("Buscar");bb.setOnClickListener(x->{busca=b.getText().toString().trim();telaPacientes();});
  kBusca.addView(bb);
  String where=aba.equals("internado")?"status='internado'":"status!='internado'";
  Cursor c=db.getReadableDatabase().rawQuery(
   "SELECT * FROM pacientes WHERE "+where+"AND (nome LIKE ? OR baia LIKE ? OR tutor LIKE ? OR especie LIKE ?) ORDER BY "+
   (aba.equals("internado")?"baia,nome":"alta_ts DESC,id DESC"),
   new String[]{"%"+busca+"%","%"+busca+"%","%"+busca+"%","%"+busca+"%"});
  if(c.getCount()==0)root.addView(tv(aba.equals("internado")
   ?"Nenhum paciente internado. Toque em + Novo paciente."
   :"Nenhuma alta registrada ainda.",15,MUT,false));
  while(c.moveToNext()){final int id=colI(c,"id");LinearLayout k=card();
   LinearLayout linha=new LinearLayout(this);linha.setOrientation(0);
   linha.addView(fotoView(col(c,"foto"),68));
   LinearLayout colu=new LinearLayout(this);colu.setOrientation(1);colu.setPadding(dp(12),0,0,0);
   colu.addView(tv(col(c,"nome")+(col(c,"baia").isEmpty()?"":"  •  Baia "+col(c,"baia")),18,INK,true));
   colu.addView(tv(col(c,"especie")+" "+col(c,"raca")+" • "+col(c,"peso")+" kg",14,MUT,false));
   if(!col(c,"diagnostico").isEmpty())colu.addView(tv("Dx: "+col(c,"diagnostico"),14,INK,false));
   LinearLayout chips=new LinearLayout(this);chips.setOrientation(0);
   if(aba.equals("internado")){
    String prox=proximaDose(id);if(!prox.isEmpty())chips.addView(chip(prox,PEACH,AMB));
    int comp=complicacoesAtivas(id);if(comp>0)chips.addView(chip(comp+" complicação(ões)",0xFFFDECEA,RED));
   }else chips.addView(chip(rotuloStatus(col(c,"status"))+" • "+fmt(colL(c,"alta_ts")),MINT,TEALD));
   colu.addView(chips);linha.addView(colu);k.addView(linha);
   k.setOnClickListener(v->telaPaciente(id));}
  c.close();
  Button novo=btn("+ Novo paciente",TEAL);novo.setOnClickListener(v->formPaciente(-1));root.addView(novo);
  Button plantao=btnGhost("Passagem de plantão");
  plantao.setOnClickListener(v->telaPlantao());root.addView(plantao);
  Button cat=btnGhost("Catálogos");
  cat.setOnClickListener(v->telaCatalogos());root.addView(cat);
  Button bkp=btnGhost("Backup");
  bkp.setOnClickListener(v->telaBackup());root.addView(bkp);
  root.addView(tv("Referência rápida — Cão: FC 60–140, FR 10–30, T° 37,5–39,2°C • Gato: FC 140–220, FR 20–42, T° 37,8–39,2°C • TPC <2s • Glicemia 70–150 mg/dL. Silvestres: conferir faixa da espécie.",12,MUT,false));}
 String rotuloStatus(String s){return s.equals("obito")?"Óbito":s.equals("transferencia")?"Transferência":"Alta";}
 int complicacoesAtivas(int pid){Cursor c=db.getReadableDatabase().rawQuery(
  "SELECT COUNT(*) FROM complicacoes WHERE paciente=? AND resolvida=0",new String[]{""+pid});
  int n=c.moveToFirst()?c.getInt(0):0;c.close();return n;}
 ImageView fotoView(String path,int tam){ImageView iv=new ImageView(this);
  iv.setLayoutParams(new LinearLayout.LayoutParams(dp(tam),dp(tam)));
  iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setBackground(round(0xFFEFF1F0,10));iv.setClipToOutline(true);
  if(path!=null&&!path.isEmpty()&&new File(path).exists()){
   Bitmap bm=BitmapFactory.decodeFile(path);if(bm!=null)iv.setImageBitmap(bm);
   else iv.setImageResource(android.R.drawable.ic_menu_gallery);}
  else iv.setImageResource(android.R.drawable.ic_menu_gallery);return iv;}
 String proximaDose(int pid){Cursor c=db.getReadableDatabase().rawQuery(
  "SELECT nome,proxima FROM meds WHERE paciente=? AND ativo=1 ORDER BY proxima LIMIT 1",new String[]{""+pid});
  String s="";if(c.moveToFirst()){long p=c.getLong(1);
   s=c.getString(0)+" "+hora(p)+(p<System.currentTimeMillis()?" (atrasada)":"");}c.close();return s;}

 // ---------------- cadastro fácil ----------------
 void formPaciente(int id){root.removeAllViews();fotoTemp="";
  header(id<0?"Novo paciente":"Editar paciente","Só o nome é obrigatório — o resto pode completar depois");
  Map<String,String> v=new HashMap<>();
  if(id>=0){Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM pacientes WHERE id=?",new String[]{""+id});
   if(c.moveToFirst())for(int i=0;i<c.getColumnCount();i++)v.put(c.getColumnName(i),c.isNull(i)?"":c.getString(i));
   c.close();fotoTemp=v.getOrDefault("foto","");}
  LinearLayout k=card();
  k.addView(tv("Foto",15,TEALD,true));
  final ImageView preview=fotoView(fotoTemp,110);k.addView(preview);
  LinearLayout fotoBtns=new LinearLayout(this);fotoBtns.setOrientation(0);
  Button cam=btn("Tirar foto",TEAL);Button gal=btnGhost("Galeria");
  LinearLayout.LayoutParams pf=new LinearLayout.LayoutParams(0,dp(52),1);pf.setMargins(dp(3),dp(6),dp(3),dp(6));
  cam.setLayoutParams(pf);gal.setLayoutParams(pf);
  cam.setOnClickListener(x->tirarFoto());gal.setOnClickListener(x->{
   Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");startActivityForResult(i,7);});
  fotoBtns.addView(cam);fotoBtns.addView(gal);k.addView(fotoBtns);
  EditText nome=campo(k,"Nome do paciente *","Ex.: Thor",v.getOrDefault("nome",""),false);
  List<String> especies=catalogo("especie");
  final AutoCompleteTextView esp=campoAuto(k,"Espécie (inclui silvestres)","Cão, Gato, Ave silvestre...",v.getOrDefault("especie","Cão"),especies);
  final AutoCompleteTextView raca=campoAuto(k,"Raça / nome científico","Digite ou escolha — fica salvo",v.getOrDefault("raca",""),racasDe(esp.getText().toString()));
  esp.setOnItemClickListener((p,view,pos,i)->raca.setAdapter(new ArrayAdapter<>(this,
   android.R.layout.simple_dropdown_item_1line,racasDe(esp.getText().toString()))));
  LinearLayout dois=new LinearLayout(this);dois.setOrientation(0);
  LinearLayout c1=new LinearLayout(this);c1.setOrientation(1);
  LinearLayout c2=new LinearLayout(this);c2.setOrientation(1);
  c1.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));c2.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  c2.setPadding(dp(10),0,0,0);
  EditText peso=campo(c1,"Peso (kg)","0,0",v.getOrDefault("peso",""),true);
  EditText baia=campo(c2,"Baia","Ex.: 03",v.getOrDefault("baia",""),false);
  dois.addView(c1);dois.addView(c2);k.addView(dois);
  EditText dx=campo(k,"Diagnóstico / motivo","Opcional",v.getOrDefault("diagnostico",""),false);
  LinearLayout k2=card();k2.addView(tv("Tutor e cuidados (opcional)",16,TEALD,true));
  EditText tutor=campo(k2,"Tutor","Nome",v.getOrDefault("tutor",""),false);
  EditText tel=campo(k2,"Telefone do tutor","WhatsApp",v.getOrDefault("telefone",""),false);
  EditText alerg=campo(k2,"Alergias","Se houver",v.getOrDefault("alergias",""),false);
  EditText fluido=campo(k2,"Fluidoterapia","Ex.: RL 20 ml/h",v.getOrDefault("fluido",""),false);
  root.addView(tv("Medicação pode ser lançada depois, no prontuário.",14,MUT,false));
  Button salvar=btn(id<0?"Salvar e admitir":"Salvar",TEAL);
  salvar.setOnClickListener(x->{if(nome.getText().toString().trim().isEmpty()){toast("Informe o nome");return;}
   String especie=esp.getText().toString().trim();if(especie.isEmpty())especie="Cão";
   salvarCatalogo("especie",especie,"");
   salvarCatalogo("raca",raca.getText().toString(),especie);
   ContentValues cv=new ContentValues();
   cv.put("nome",nome.getText().toString().trim());cv.put("especie",especie);
   cv.put("raca",raca.getText().toString().trim());cv.put("peso",peso.getText().toString());
   cv.put("tutor",tutor.getText().toString());cv.put("telefone",tel.getText().toString());
   cv.put("baia",baia.getText().toString());cv.put("diagnostico",dx.getText().toString());
   cv.put("alergias",alerg.getText().toString());cv.put("foto",fotoTemp);cv.put("fluido",fluido.getText().toString());
   SQLiteDatabase w=db.getWritableDatabase();int pid=id;
   if(id<0){cv.put("status","internado");cv.put("admissao",System.currentTimeMillis());cv.put("alta_ts",0);
    pid=(int)w.insert("pacientes",null,cv);
    for(String item:CHECK){ContentValues cc=new ContentValues();cc.put("paciente",pid);
     cc.put("item",item);cc.put("feito",0);w.insert("checklist",null,cc);}
    toast("Paciente admitido");}
   else w.update("pacientes",cv,"id=?",new String[]{""+id});
   telaPaciente(pid);});
  root.addView(salvar);
  Button vol=btnGhost("← Voltar");vol.setOnClickListener(x->{if(id<0)telaPacientes();else telaPaciente(id);});
  root.addView(vol);}
 File arquivoFotoTemp;
 void tirarFoto(){try{arquivoFotoTemp=new File(getFilesDir(),"foto_"+System.currentTimeMillis()+".jpg");
   Uri uri=new Uri.Builder().scheme("content").authority("br.vetplantao.app.fotos")
    .appendPath(arquivoFotoTemp.getName()).build();
   Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);i.putExtra(MediaStore.EXTRA_OUTPUT,uri);
   i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
   startActivityForResult(i,8);}catch(Exception e){toast("Câmera não disponível neste aparelho");}}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
  if(res!=RESULT_OK)return;
  if(req==8){if(arquivoFotoTemp!=null&&arquivoFotoTemp.exists()&&arquivoFotoTemp.length()>0){
    fotoTemp=arquivoFotoTemp.getAbsolutePath();toast("Foto anexada");}
   else if(data!=null&&data.getExtras()!=null&&data.getExtras().get("data") instanceof Bitmap){
    try{File f=new File(getFilesDir(),"foto_"+System.currentTimeMillis()+".jpg");
     FileOutputStream o=new FileOutputStream(f);
     ((Bitmap)data.getExtras().get("data")).compress(Bitmap.CompressFormat.JPEG,90,o);o.close();
     fotoTemp=f.getAbsolutePath();toast("Foto anexada");}catch(Exception e){}}
   return;}
  if(req==7&&data!=null){try{Uri u=data.getData();
   File f=new File(getFilesDir(),"foto_"+System.currentTimeMillis()+".jpg");
   InputStream in=getContentResolver().openInputStream(u);FileOutputStream out=new FileOutputStream(f);
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);in.close();out.close();
   fotoTemp=f.getAbsolutePath();toast("Foto anexada ");}catch(Exception e){toast("Não consegui anexar a foto");}}
  if(req==21&&data!=null&&data.getData()!=null)exportarPara(data.getData());
  if(req==22&&data!=null&&data.getData()!=null)pedirSenhaImportar(data.getData());}

 // ---------------- prontuário ----------------
 void telaPaciente(int id){root.removeAllViews();
  Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM pacientes WHERE id=?",new String[]{""+id});
  if(!c.moveToFirst()){c.close();telaPacientes();return;}
  String nome=col(c,"nome"),esp=col(c,"especie"),status=col(c,"status");
  boolean internado=status.equals("internado");
  header(nome+(col(c,"baia").isEmpty()?"":"  •  Baia "+col(c,"baia")),
   internado?"Internado desde "+fmt(colL(c,"admissao")):rotuloStatus(status)+"em "+fmt(colL(c,"alta_ts")));
  LinearLayout cab=card();LinearLayout linha=new LinearLayout(this);linha.setOrientation(0);
  linha.addView(fotoView(col(c,"foto"),92));
  LinearLayout colu=new LinearLayout(this);colu.setOrientation(1);colu.setPadding(dp(12),0,0,0);
  colu.addView(tv(esp+" "+col(c,"raca")+" • "+col(c,"peso")+" kg",15,MUT,false));
  if(!col(c,"tutor").isEmpty())colu.addView(tv("Tutor: "+col(c,"tutor")+" "+col(c,"telefone"),14,MUT,false));
  if(!col(c,"diagnostico").isEmpty())colu.addView(tv("Dx: "+col(c,"diagnostico"),15,INK,false));
  if(!col(c,"alergias").isEmpty())colu.addView(tv("Alergias: "+col(c,"alergias"),14,RED,true));
  if(!col(c,"fluido").isEmpty())colu.addView(tv("Fluido: "+col(c,"fluido"),14,TEAL,false));
  linha.addView(colu);cab.addView(linha);c.close();

  // complicações
  secao("Complicações");
  Cursor cp=db.getReadableDatabase().rawQuery(
   "SELECT * FROM complicacoes WHERE paciente=? ORDER BY resolvida,ts DESC",new String[]{""+id});
  if(cp.getCount()==0)root.addView(tv("Nenhuma complicação marcada.",14,MUT,false));
  while(cp.moveToNext()){final int cid=colI(cp,"id");boolean res=colI(cp,"resolvida")==1;
   LinearLayout k=card();if(!res)k.setBackground(round(0xFFFFF8E1,20));
   k.addView(tv((res?"Resolvida: ":"")+col(cp,"texto")+"  •  "+col(cp,"gravidade"),16,res?MUT:INK,!res));
   k.addView(tv(fmt(colL(cp,"ts"))+(res?" • resolvida":""),13,MUT,false));
   if(!res&&internado){Button r=btnGhost("Marcar resolvida");
    r.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("resolvida",1);
     db.getWritableDatabase().update("complicacoes",cv,"id=?",new String[]{""+cid});telaPaciente(id);});
    k.addView(r);}}cp.close();
  if(internado){Button addC=btnGhost("+ Marcar complicação");
   addC.setOnClickListener(x->formComplicacao(id));root.addView(addC);}

  // vitais
  secao("Sinais vitais");
  Cursor vt=db.getReadableDatabase().rawQuery("SELECT * FROM vitais WHERE paciente=? ORDER BY ts DESC LIMIT 6",new String[]{""+id});
  if(vt.getCount()==0)root.addView(tv("Nenhum registro ainda.",14,MUT,false));
  boolean primeiro=true;
  while(vt.moveToNext()){LinearLayout k=card();
   k.addView(tv(fmt(colL(vt,"ts"))+"FC "+col(vt,"fc")+"FR "+col(vt,"fr")+"T° "+col(vt,"temp")+"°C",
    16,primeiro?INK:MUT,primeiro));
   k.addView(tv("Mucosas "+col(vt,"mucosa")+" • TPC "+col(vt,"tpc")+"s • Glicemia "+col(vt,"glicemia")+" mg/dL"+(col(vt,"obs").isEmpty()?"":" • "+col(vt,"obs")),14,MUT,false));
   String alerta=alertaVitais(esp,col(vt,"fc"),col(vt,"fr"),col(vt,"temp"),col(vt,"glicemia"));
   if(!alerta.isEmpty())k.addView(tv(alerta,14,RED,true));primeiro=false;}vt.close();
  if(internado){Button addV=btn("+ Lançar sinais vitais",TEAL);
   addV.setOnClickListener(x->formVitais(id,esp));root.addView(addV);}

  // medicações
  secao("Medicações");
  Cursor m=db.getReadableDatabase().rawQuery("SELECT * FROM meds WHERE paciente=? AND ativo=1 ORDER BY proxima",new String[]{""+id});
  if(m.getCount()==0)root.addView(tv("Nenhuma medicação programada.",14,MUT,false));
  while(m.moveToNext()){final int mid=colI(m,"id");final long prox=colL(m,"proxima");final int freq=colI(m,"freq");
   LinearLayout k=card();
   k.addView(tv(col(m,"nome")+" "+col(m,"dose")+" "+col(m,"via")+" • de "+freq+"/"+freq+"h",16,INK,true));
   k.addView(tv("Próxima dose: "+fmt(prox)+(prox<System.currentTimeMillis()?" — ATRASADA":""),
    15,prox<System.currentTimeMillis()?RED:AMB,true));
   if(internado){Button dar=btn("Administrar agora",TEAL);
    dar.setOnClickListener(x->{long agora=System.currentTimeMillis();long nova=prox;
     while(nova<=agora)nova+=freq*3600000L;
     ContentValues cv=new ContentValues();cv.put("proxima",nova);
     db.getWritableDatabase().update("meds",cv,"id=?",new String[]{""+mid});
     ContentValues d=new ContentValues();d.put("med",mid);d.put("paciente",id);d.put("ts",agora);
     db.getWritableDatabase().insert("doses",null,d);agendar(mid);
     toast("Dose registrada. Próxima: "+fmt(nova));telaPaciente(id);});k.addView(dar);
    Button parar=btnGhost("Suspender medicação");
    parar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("ativo",0);
     db.getWritableDatabase().update("meds",cv,"id=?",new String[]{""+mid});telaPaciente(id);});k.addView(parar);}}m.close();
  if(internado){Button addM=btn("+ Nova medicação",TEAL);
   addM.setOnClickListener(x->formMed(id));root.addView(addM);}

  // procedimentos + exames
  secao("Procedimentos e exames");
  Cursor pr=db.getReadableDatabase().rawQuery("SELECT * FROM procedimentos WHERE paciente=? ORDER BY feito,quando",new String[]{""+id});
  while(pr.moveToNext()){final int pid2=colI(pr,"id");LinearLayout k=card();
   k.addView(tv((colI(pr,"feito")==1?"Feito: ":"Pendente: ")+col(pr,"nome")+" • "+fmt(colL(pr,"quando")),15,INK,false));
   if(!col(pr,"obs").isEmpty())k.addView(tv(col(pr,"obs"),14,MUT,false));
   if(colI(pr,"feito")==0&&internado){Button feito=btnGhost("Marcar feito");
    feito.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("feito",1);
     db.getWritableDatabase().update("procedimentos",cv,"id=?",new String[]{""+pid2});telaPaciente(id);});
    k.addView(feito);}}pr.close();
  Cursor ex=db.getReadableDatabase().rawQuery("SELECT * FROM exames WHERE paciente=? ORDER BY quando",new String[]{""+id});
  while(ex.moveToNext()){final int eid=colI(ex,"id");LinearLayout k=card();
   k.addView(tv((colI(ex,"feito")==1?"Feito: ":"Pendente: ")+col(ex,"tipo")+" • "+fmt(colL(ex,"quando")),15,INK,false));
   if(!col(ex,"resultado").isEmpty())k.addView(tv(col(ex,"resultado"),14,MUT,false));
   if(colI(ex,"feito")==0&&internado){Button feito=btnGhost("Marcar feito / lançar resultado");
    feito.setOnClickListener(x->formResultado(eid,id));k.addView(feito);}}ex.close();
  if(internado){Button addP=btn("+ Procedimento",TEAL);
   addP.setOnClickListener(x->formProcedimento(id));root.addView(addP);
   Button addE=btnGhost("+ Agendar exame");addE.setOnClickListener(x->formExame(id));root.addView(addE);}

  // checklist
  secao("Checklist de admissão");
  LinearLayout kck=card();
  Cursor ck=db.getReadableDatabase().rawQuery("SELECT * FROM checklist WHERE paciente=? ORDER BY id",new String[]{""+id});
  while(ck.moveToNext()){final int cid=colI(ck,"id");CheckBox cb=new CheckBox(this);
   cb.setButtonTintList(android.content.res.ColorStateList.valueOf(TEAL));cb.setText(col(ck,"item"));cb.setTextSize(15);cb.setTextColor(INK);cb.setChecked(colI(ck,"feito")==1);
   cb.setPadding(dp(6),dp(8),dp(6),dp(8));
   cb.setOnCheckedChangeListener((b,sel)->{ContentValues cv=new ContentValues();cv.put("feito",sel?1:0);
    db.getWritableDatabase().update("checklist",cv,"id=?",new String[]{""+cid});});
   kck.addView(cb);}ck.close();

  Button edit=btnGhost("Editar paciente");edit.setOnClickListener(x->formPaciente(id));root.addView(edit);
  if(internado){Button alta=btnGhost("Dar alta / encerrar internação");
   alta.setOnClickListener(x->dialogAlta(id));root.addView(alta);}
  else{Button re=btn("↩ Readmitir (voltar a internado)",TEAL);
   re.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("status","internado");
    cv.put("admissao",System.currentTimeMillis());cv.put("alta_ts",0);
    db.getWritableDatabase().update("pacientes",cv,"id=?",new String[]{""+id});
    aba="internado";toast("Paciente readmitido");telaPaciente(id);});root.addView(re);}
  Button vol=btn("← Pacientes",TEAL);vol.setOnClickListener(x->telaPacientes());root.addView(vol);}
 void dialogAlta(int id){new AlertDialog.Builder(this).setTitle("Encerrar internação")
  .setItems(new String[]{"Alta","Transferência","Óbito"},(d,w)->{
   String[] st={"alta","transferencia","obito"};
   ContentValues cv=new ContentValues();cv.put("status",st[w]);cv.put("alta_ts",System.currentTimeMillis());
   db.getWritableDatabase().update("pacientes",cv,"id=?",new String[]{""+id});
   ContentValues cm=new ContentValues();cm.put("ativo",0);
   db.getWritableDatabase().update("meds",cm,"paciente=?",new String[]{""+id});
   aba="alta";toast(rotuloStatus(st[w])+"registrada");telaPacientes();})
  .setNegativeButton("Cancelar",null).show();}

 void formComplicacao(int id){root.removeAllViews();header("Marcar complicação","Fica em destaque no prontuário e no plantão");
  LinearLayout k=card();
  AutoCompleteTextView texto=campoAuto(k,"Complicação *","Ex.: Vômito, dispneia, hipotermia...",
   "",Arrays.asList("Vômito","Diarreia","Dispneia","Hipotermia","Hipertermia","Hipoglicemia","Dor não controlada",
    "Convulsão","Sangramento","Não urinou","Não comeu","Cateter perdido","Queda de pressão","Arritmia"));
  Spinner grav=seletor(k,"Gravidade",new String[]{"Leve","Moderada","Grave"},0);
  Button salvar=btn("Marcar complicação",TEAL);
  salvar.setOnClickListener(x->{if(texto.getText().toString().trim().isEmpty()){toast("Descreva a complicação");return;}
   ContentValues cv=new ContentValues();cv.put("paciente",id);cv.put("ts",System.currentTimeMillis());
   cv.put("texto",texto.getText().toString().trim());cv.put("gravidade",grav.getSelectedItem().toString());
   cv.put("resolvida",0);db.getWritableDatabase().insert("complicacoes",null,cv);
   toast("Complicação registrada");telaPaciente(id);});root.addView(salvar);
  Button vol=btnGhost("← Voltar");vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}

 String alertaVitais(String esp,String fcS,String frS,String tS,String gS){
  double fc=num(fcS),fr=num(frS),t=num(tS),g=num(gS);StringBuilder s=new StringBuilder();
  boolean gato=esp!=null&&esp.equalsIgnoreCase("Gato"),cao=esp!=null&&esp.equalsIgnoreCase("Cão");
  if(cao||gato){if(fc>0&&(fc<(gato?140:60)||fc>(gato?220:140)))s.append("FC fora da faixa. ");
   if(fr>0&&(fr<(gato?20:10)||fr>(gato?42:30)))s.append("FR fora da faixa. ");}
  if(t>0&&(t<37.5||t>39.2))s.append("Temperatura fora da faixa. ");
  if(g>0&&(g<70||g>150))s.append("Glicemia fora da faixa. ");
  return s.toString().trim();}
 void formVitais(int id,String esp){root.removeAllViews();header("Sinais vitais","Paciente: "+esp);
  root.addView(tv(esp.equalsIgnoreCase("Gato")?"Normal gato: FC 140–220 • FR 20–42 • T° 37,8–39,2"
   :esp.equalsIgnoreCase("Cão")?"Normal cão: FC 60–140 • FR 10–30 • T° 37,5–39,2"
   :"Espécie silvestre/outra: confira a faixa de referência da espécie.",13,MUT,false));
  LinearLayout k=card();
  EditText fc=campo(k,"FC (bpm)","","",true),fr=campo(k,"FR (mpm)","","",true),temp=campo(k,"Temperatura (°C)","","",true);
  Spinner muc=seletor(k,"Mucosas",new String[]{"Rosadas","Pálidas","Congestas","Ictéricas","Cianóticas"},0);
  EditText tpc=campo(k,"TPC (segundos)","","",true),gli=campo(k,"Glicemia (mg/dL)","","",true),
   obs=campo(k,"Observações","Dor, apetite, urina, fezes...","",false);
  Button salvar=btn("Salvar lançamento",TEAL);
  salvar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("paciente",id);
   cv.put("ts",System.currentTimeMillis());cv.put("fc",fc.getText().toString());cv.put("fr",fr.getText().toString());
   cv.put("temp",temp.getText().toString());cv.put("mucosa",muc.getSelectedItem().toString());
   cv.put("tpc",tpc.getText().toString());cv.put("glicemia",gli.getText().toString());cv.put("obs",obs.getText().toString());
   db.getWritableDatabase().insert("vitais",null,cv);
   String a=alertaVitais(esp,fc.getText().toString(),fr.getText().toString(),temp.getText().toString(),gli.getText().toString());
   toast(a.isEmpty()?"Vitais dentro da faixa":" "+a);telaPaciente(id);});root.addView(salvar);
  Button vol=btnGhost("← Voltar");vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}
 void formMed(int id){root.removeAllViews();header("Nova medicação","Horários e lembrete automáticos");
  LinearLayout k=card();
  AutoCompleteTextView nome=campoAuto(k,"Medicamento *","Digite ou escolha do catálogo salvo","",catalogo("medicamento"));
  EditText dose=campo(k,"Dose","Ex.: 25 mg/kg = 0,5 ml","",false);
  Spinner via=seletor(k,"Via",new String[]{"IV","IM","SC","VO","Tópico","Inalação","Oftálmica","Otológica"},0);
  Spinner freq=seletor(k,"Frequência",new String[]{"de 4/4h","de 6/6h","de 8/8h","de 12/12h","de 24/24h","dose única"},2);
  EditText emHoras=campo(k,"Primeira dose em quantas horas?","0 = agora","0",true);
  Button salvar=btn("Programar medicação",TEAL);
  salvar.setOnClickListener(x->{if(nome.getText().toString().trim().isEmpty()){toast("Informe o medicamento");return;}
   salvarCatalogo("medicamento",nome.getText().toString(),"");
   int[] horas={4,6,8,12,24,24};int f=horas[freq.getSelectedItemPosition()];
   long prox=System.currentTimeMillis()+(long)(num(emHoras.getText().toString())*3600000);
   ContentValues cv=new ContentValues();cv.put("paciente",id);cv.put("nome",nome.getText().toString().trim());
   cv.put("dose",dose.getText().toString());cv.put("via",via.getSelectedItem().toString());
   cv.put("freq",f);cv.put("inicio",System.currentTimeMillis());cv.put("proxima",prox);cv.put("ativo",1);
   long mid=db.getWritableDatabase().insert("meds",null,cv);agendar((int)mid);
   toast("Programado. Dose às "+fmt(prox)+" ");telaPaciente(id);});root.addView(salvar);
  Button vol=btnGhost("← Voltar");vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}
 void formProcedimento(int id){root.removeAllViews();header("Procedimento","Catálogo salvo — reutilize nos próximos pacientes");
  LinearLayout k=card();
  AutoCompleteTextView nome=campoAuto(k,"Procedimento *","Digite ou escolha","",catalogo("procedimento"));
  EditText emHoras=campo(k,"Em quantas horas?","0 = agora","0",true);
  EditText obs=campo(k,"Observação","Opcional","",false);
  Button salvar=btn("Agendar procedimento",TEAL);
  salvar.setOnClickListener(x->{if(nome.getText().toString().trim().isEmpty()){toast("Informe o procedimento");return;}
   salvarCatalogo("procedimento",nome.getText().toString(),"");
   ContentValues cv=new ContentValues();cv.put("paciente",id);cv.put("nome",nome.getText().toString().trim());
   cv.put("quando",System.currentTimeMillis()+(long)(num(emHoras.getText().toString())*3600000));
   cv.put("feito",0);cv.put("obs",obs.getText().toString());
   db.getWritableDatabase().insert("procedimentos",null,cv);toast("Procedimento agendado ");telaPaciente(id);});
  root.addView(salvar);
  Button vol=btnGhost("← Voltar");vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}
 void formExame(int id){root.removeAllViews();header("Agendar exame","");
  LinearLayout k=card();
  AutoCompleteTextView tipo=campoAuto(k,"Exame","Digite ou escolha","Hemograma",
   Arrays.asList("Hemograma","Bioquímico (ureia/creatinina/ALT)","Glicemia seriada","Ultrassom","Raio-X",
    "Urinálise","Lactato","Gasometria","Coprológico","Citologia","Outro"));
  EditText emHoras=campo(k,"Em quantas horas?","Ex.: 2","2",true);
  Button salvar=btn("Agendar",TEAL);
  salvar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("paciente",id);
   cv.put("tipo",tipo.getText().toString());
   cv.put("quando",System.currentTimeMillis()+(long)(num(emHoras.getText().toString())*3600000));
   cv.put("resultado","");cv.put("feito",0);db.getWritableDatabase().insert("exames",null,cv);
   toast("Exame agendado ");telaPaciente(id);});root.addView(salvar);
  Button vol=btnGhost("← Voltar");vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}
 void formResultado(int eid,int pid){root.removeAllViews();header("Resultado do exame","");
  LinearLayout k=card();EditText res=campo(k,"Resultado / observação","","",false);
  Button salvar=btn("Salvar",TEAL);
  salvar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("feito",1);
   cv.put("resultado",res.getText().toString());
   db.getWritableDatabase().update("exames",cv,"id=?",new String[]{""+eid});telaPaciente(pid);});
  root.addView(salvar);}

 // ---------------- catálogos ----------------
 void telaCatalogos(){root.removeAllViews();header("Catálogos","Tudo que você cadastra fica salvo e reutilizável");
  String[][] tipos={{"especie","Espécies (inclui silvestres)"},{"raca","Raças / nomes científicos"},
   {"medicamento","Medicamentos"},{"procedimento","Procedimentos"}};
  for(String[] t:tipos){secao(t[1]);
   Cursor c=db.getReadableDatabase().rawQuery("SELECT id,nome,extra FROM catalogo WHERE tipo=? ORDER BY nome",new String[]{t[0]});
   LinearLayout k=card();
   if(c.getCount()==0)k.addView(tv("Nada cadastrado ainda.",14,MUT,false));
   while(c.moveToNext()){final int cid=c.getInt(0);
    LinearLayout linha=new LinearLayout(this);linha.setOrientation(0);linha.setGravity(Gravity.CENTER_VERTICAL);
    TextView nome=tv(c.getString(1)+(c.getString(2).isEmpty()?"":"  •  "+c.getString(2)),15,INK,false);
    nome.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));linha.addView(nome);
    Button del=btnGhost("Excluir");del.setLayoutParams(new LinearLayout.LayoutParams(dp(104),dp(44)));
    del.setOnClickListener(x->{db.getWritableDatabase().delete("catalogo","id=?",new String[]{""+cid});telaCatalogos();});
    linha.addView(del);k.addView(linha);}c.close();
   EditText novo=campo(k,"Novo item","Nome","",false);
   EditText extra=t[0].equals("raca")?campo(k,"Espécie da raça","Ex.: Cão","",false):null;
   Button add=btn("+ Adicionar",TEAL);
   add.setOnClickListener(x->{salvarCatalogo(t[0],novo.getText().toString(),extra==null?"":extra.getText().toString().trim());
    telaCatalogos();});k.addView(add);}
  Button vol=btn("← Pacientes",TEAL);vol.setOnClickListener(x->telaPacientes());root.addView(vol);}

 // ---------------- backup com senha ----------------
 String senhaBackup="";
 void telaBackup(){root.removeAllViews();header("Backup","Arquivo criptografado. Sem a senha, não abre.");
  LinearLayout k=card();
  k.addView(tv("Exporta pacientes, vitais, medicações, complicações, procedimentos, catálogos e fotos num único arquivo protegido (AES-256). Guarde a senha: sem ela não há recuperação.",15,INK,false));
  EditText senha=campo(k,"Senha do backup *","Mínimo 6 caracteres","",false);
  senha.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  Button exp=btn("Exportar backup",TEAL);
  exp.setOnClickListener(x->{if(senha.getText().toString().length()<6){toast("Senha com pelo menos 6 caracteres");return;}
   senhaBackup=senha.getText().toString();
   Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");
   i.putExtra(Intent.EXTRA_TITLE,"vetplantao-backup-"+new SimpleDateFormat("yyyy-MM-dd").format(new Date())+"-protegido.json");
   startActivityForResult(i,21);});k.addView(exp);
  Button imp=btnGhost("Importar backup");
  imp.setOnClickListener(x->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");
   startActivityForResult(i,22);});k.addView(imp);
  Button vol=btn("← Pacientes",TEAL);vol.setOnClickListener(x->telaPacientes());root.addView(vol);}
 JSONObject dumpBanco()throws Exception{JSONObject raiz=new JSONObject();
  raiz.put("app","VetPlantao");raiz.put("versao",2);raiz.put("exportado",System.currentTimeMillis());
  JSONObject tabelas=new JSONObject();
  for(String t:new String[]{"pacientes","vitais","meds","doses","exames","checklist","catalogo","complicacoes","procedimentos"}){
   JSONArray arr=new JSONArray();
   Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM "+t,null);
   while(c.moveToNext()){JSONObject o=new JSONObject();
    for(int i=0;i<c.getColumnCount();i++){if(c.isNull(i))continue;
     int tipo=c.getType(i);
     if(tipo==Cursor.FIELD_TYPE_INTEGER)o.put(c.getColumnName(i),c.getLong(i));
     else if(tipo==Cursor.FIELD_TYPE_FLOAT)o.put(c.getColumnName(i),c.getDouble(i));
     else o.put(c.getColumnName(i),c.getString(i));}
    arr.put(o);}c.close();tabelas.put(t,arr);}
  raiz.put("tabelas",tabelas);
  JSONObject fotos=new JSONObject();
  Cursor c=db.getReadableDatabase().rawQuery("SELECT foto FROM pacientes WHERE foto IS NOT NULL AND foto!=''",null);
  while(c.moveToNext()){File f=new File(c.getString(0));
   if(f.exists()){byte[] bytes=new byte[(int)f.length()];
    FileInputStream in=new FileInputStream(f);int lido=0,n;
    while((n=in.read(bytes,lido,bytes.length-lido))>0)lido+=n;in.close();
    fotos.put(f.getName(),Base64.encodeToString(bytes,Base64.NO_WRAP));}}c.close();
  raiz.put("fotos",fotos);return raiz;}
 byte[] chave(String senha,byte[] salt)throws Exception{
  PBEKeySpec spec=new PBEKeySpec(senha.toCharArray(),salt,600000,256);
  return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
 void exportarPara(Uri uri){try{
   byte[] salt=new byte[16],iv=new byte[12];SecureRandom r=new SecureRandom();
   r.nextBytes(salt);r.nextBytes(iv);
   Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
   cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(chave(senhaBackup,salt),"AES"),new GCMParameterSpec(128,iv));
   byte[] cifrado=cipher.doFinal(dumpBanco().toString().getBytes(StandardCharsets.UTF_8));
   JSONObject env=new JSONObject();env.put("app","VetPlantao");env.put("protegido",true);
   env.put("algoritmo","AES-256-GCM");env.put("kdf","PBKDF2-HMAC-SHA256");env.put("iteracoes",600000);
   env.put("salt",Base64.encodeToString(salt,Base64.NO_WRAP));
   env.put("iv",Base64.encodeToString(iv,Base64.NO_WRAP));
   env.put("dados",Base64.encodeToString(cifrado,Base64.NO_WRAP));
   OutputStream out=getContentResolver().openOutputStream(uri);
   out.write(env.toString(2).getBytes(StandardCharsets.UTF_8));out.close();
   toast("Backup protegido exportado ");}catch(Exception e){toast("Erro ao exportar: "+e.getMessage());}}
 void pedirSenhaImportar(final Uri uri){
  EditText senha=new EditText(this);senha.setHint("Senha do backup");
  senha.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  new AlertDialog.Builder(this).setTitle("Importar backup")
   .setMessage("Isso substitui os dados atuais deste aparelho pelos do backup.")
   .setView(senha).setNegativeButton("Cancelar",null)
   .setPositiveButton("Importar",(d,w)->importarDe(uri,senha.getText().toString())).show();}
 void importarDe(Uri uri,String senha){try{
   InputStream in=getContentResolver().openInputStream(uri);
   ByteArrayOutputStream bos=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
   while((n=in.read(buf))>0)bos.write(buf,0,n);in.close();
   JSONObject env=new JSONObject(bos.toString("UTF-8"));
   JSONObject raiz;
   if(env.optBoolean("protegido")){
    byte[] salt=Base64.decode(env.getString("salt"),Base64.DEFAULT);
    byte[] iv=Base64.decode(env.getString("iv"),Base64.DEFAULT);
    Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.DECRYPT_MODE,new SecretKeySpec(chave(senha,salt),"AES"),new GCMParameterSpec(128,iv));
    raiz=new JSONObject(new String(cipher.doFinal(
     Base64.decode(env.getString("dados"),Base64.DEFAULT)),StandardCharsets.UTF_8));}
   else raiz=env;
   JSONObject tabelas=raiz.getJSONObject("tabelas");
   SQLiteDatabase w=db.getWritableDatabase();w.beginTransaction();
   try{for(String t:new String[]{"doses","vitais","meds","exames","checklist","complicacoes","procedimentos","pacientes","catalogo"})
     w.delete(t,null,null);
    for(String t:new String[]{"pacientes","vitais","meds","doses","exames","checklist","catalogo","complicacoes","procedimentos"}){
     JSONArray arr=tabelas.optJSONArray(t);if(arr==null)continue;
     for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);ContentValues cv=new ContentValues();
      Iterator<String> keys=o.keys();
      while(keys.hasNext()){String key=keys.next();Object val=o.get(key);
       if(val instanceof Number){
        if(key.equals("id")||key.endsWith("_ts")||key.equals("ts")||key.equals("proxima")||key.equals("inicio")
         ||key.equals("quando")||key.equals("admissao")||key.equals("paciente")||key.equals("med")
         ||key.equals("freq")||key.equals("ativo")||key.equals("feito")||key.equals("resolvida"))
         cv.put(key,((Number)val).longValue());
        else cv.put(key,val.toString());}
       else cv.put(key,val.toString());}
      w.insert(t,null,cv);}}
    w.setTransactionSuccessful();}finally{w.endTransaction();}
   JSONObject fotos=raiz.optJSONObject("fotos");
   if(fotos!=null){Iterator<String> keys=fotos.keys();
    while(keys.hasNext()){String nome=keys.next();
     File f=new File(getFilesDir(),nome);
     FileOutputStream out=new FileOutputStream(f);
     out.write(Base64.decode(fotos.getString(nome),Base64.DEFAULT));out.close();}}
   // corrige caminhos de foto para este aparelho
   Cursor c=w.rawQuery("SELECT id,foto FROM pacientes WHERE foto IS NOT NULL AND foto!=''",null);
   while(c.moveToNext()){File f=new File(getFilesDir(),new File(c.getString(1)).getName());
    ContentValues cv=new ContentValues();cv.put("foto",f.exists()?f.getAbsolutePath():"");
    w.update("pacientes",cv,"id=?",new String[]{""+c.getInt(0)});}c.close();
   db.seed();reagendarTudo();toast("Backup importado");telaPacientes();
  }catch(Exception e){toast("Não abriu — senha errada ou arquivo inválido");}}

 // ---------------- plantão ----------------
 String textoPlantao(){StringBuilder s=new StringBuilder();
  s.append("PASSAGEM DE PLANTÃO — INTERNAÇÃO\n").append(fmt(System.currentTimeMillis())).append("\n");
  Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM pacientes WHERE status='internado' ORDER BY baia,nome",null);
  if(c.getCount()==0)s.append("\nSem pacientes internados.\n");
  while(c.moveToNext()){int id=colI(c,"id");
   s.append("\n━━━━━━━━━━━━━━\n");
   s.append("Baia ").append(col(c,"baia")).append(" — ").append(col(c,"nome"))
    .append(" (").append(col(c,"especie")).append(" ").append(col(c,"raca")).append(", ").append(col(c,"peso")).append("kg)\n");
   if(!col(c,"tutor").isEmpty())s.append("Tutor: ").append(col(c,"tutor")).append(" ").append(col(c,"telefone")).append("\n");
   if(!col(c,"diagnostico").isEmpty())s.append("Dx: ").append(col(c,"diagnostico")).append("\n");
   if(!col(c,"alergias").isEmpty())s.append("Alergias: ").append(col(c,"alergias")).append("\n");
   if(!col(c,"fluido").isEmpty())s.append("Fluido: ").append(col(c,"fluido")).append("\n");
   Cursor cp=db.getReadableDatabase().rawQuery(
    "SELECT texto,gravidade FROM complicacoes WHERE paciente=? AND resolvida=0 ORDER BY ts",new String[]{""+id});
   while(cp.moveToNext())s.append("Complicação: ").append(cp.getString(0))
     .append(" (").append(cp.getString(1)).append(")\n");cp.close();
   Cursor vt=db.getReadableDatabase().rawQuery("SELECT * FROM vitais WHERE paciente=? ORDER BY ts DESC LIMIT 1",new String[]{""+id});
   if(vt.moveToFirst()){s.append("Vitais ").append(hora(colL(vt,"ts"))).append(": FC ").append(col(vt,"fc"))
     .append("FR ").append(col(vt,"fr")).append("T° ").append(col(vt,"temp"))
     .append("mucosas ").append(col(vt,"mucosa")).append("TPC ").append(col(vt,"tpc"))
     .append("glic ").append(col(vt,"glicemia"));
    if(!col(vt,"obs").isEmpty())s.append(" • ").append(col(vt,"obs"));s.append("\n");
    String a=alertaVitais(col(c,"especie"),col(vt,"fc"),col(vt,"fr"),col(vt,"temp"),col(vt,"glicemia"));
    if(!a.isEmpty())s.append(" ").append(a).append("\n");}vt.close();
   Cursor m=db.getReadableDatabase().rawQuery("SELECT * FROM meds WHERE paciente=? AND ativo=1 ORDER BY proxima",new String[]{""+id});
   while(m.moveToNext())s.append(" ").append(col(m,"nome")).append(" ").append(col(m,"dose")).append(" ")
     .append(col(m,"via")).append(" ").append(colI(m,"freq")).append("/").append(colI(m,"freq"))
     .append("h — próxima ").append(fmt(colL(m,"proxima"))).append("\n");m.close();
   Cursor pr=db.getReadableDatabase().rawQuery("SELECT * FROM procedimentos WHERE paciente=? AND feito=0 ORDER BY quando",new String[]{""+id});
   while(pr.moveToNext())s.append("Procedimento pendente: ").append(col(pr,"nome"))
     .append(" ").append(fmt(colL(pr,"quando"))).append("\n");pr.close();
   Cursor ex=db.getReadableDatabase().rawQuery("SELECT * FROM exames WHERE paciente=? AND feito=0 ORDER BY quando",new String[]{""+id});
   while(ex.moveToNext())s.append("Exame pendente: ").append(col(ex,"tipo")).append(" ").append(fmt(colL(ex,"quando"))).append("\n");ex.close();
   Cursor ck=db.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM checklist WHERE paciente=? AND feito=0",new String[]{""+id});
   if(ck.moveToFirst()&&ck.getInt(0)>0)s.append("Checklist: ").append(ck.getInt(0)).append("itens pendentes\n");ck.close();}
  c.close();s.append("\nBom plantão.");return s.toString();}
 void telaPlantao(){root.removeAllViews();header("Passagem de plantão","Resumo automático dos internados");
  final String texto=textoPlantao();
  LinearLayout k=card();TextView t=tv(texto,14,INK,false);t.setTextIsSelectable(true);k.addView(t);
  Button copiar=btn("Copiar texto",TEAL);
  copiar.setOnClickListener(x->{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
   cm.setPrimaryClip(ClipData.newPlainText("plantao",texto));toast("Copiado");});root.addView(copiar);
  Button compartilhar=btnGhost("Compartilhar");
  compartilhar.setOnClickListener(x->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
   i.putExtra(Intent.EXTRA_TEXT,texto);startActivity(Intent.createChooser(i,"Passagem de plantão"));});root.addView(compartilhar);
  Button salvar=btnGhost("Salvar arquivo .txt");
  salvar.setOnClickListener(x->{try{File dir=new File(getExternalFilesDir(null),"plantao");dir.mkdirs();
    String nome="plantao-"+new SimpleDateFormat("yyyyMMdd-HHmm").format(new Date())+".txt";
    File f=new File(dir,nome);FileWriter w=new FileWriter(f);w.write(texto);w.close();
    toast("Salvo: "+f.getAbsolutePath());}catch(Exception e){toast("Erro ao salvar");}});root.addView(salvar);
  Button vol=btn("← Pacientes",TEAL);vol.setOnClickListener(x->telaPacientes());root.addView(vol);}

 // ---------------- lembretes ----------------
 void agendar(int mid){Cursor c=db.getReadableDatabase().rawQuery(
   "SELECT m.nome,m.dose,m.via,m.proxima,p.nome,p.baia FROM meds m JOIN pacientes p ON p.id=m.paciente WHERE m.id=? AND m.ativo=1",
   new String[]{""+mid});
  if(c.moveToFirst()){long quando=c.getLong(3);
   Intent i=new Intent(this,LembreteReceiver.class);
   i.putExtra("titulo",c.getString(4)+" (Baia "+c.getString(5)+")");
   i.putExtra("texto",c.getString(0)+" "+c.getString(1)+" "+c.getString(2));
   PendingIntent pi=PendingIntent.getBroadcast(this,mid,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
   if(quando>System.currentTimeMillis())am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,quando,pi);}c.close();}
 void reagendarTudo(){Cursor c=db.getReadableDatabase().rawQuery("SELECT id FROM meds WHERE ativo=1",null);
  while(c.moveToNext())agendar(c.getInt(0));c.close();}

 static class Db extends SQLiteOpenHelper{Db(Context c){super(c,"vetplantao.db",null,2);}
  public void onCreate(SQLiteDatabase d){criar(d);}
  void criar(SQLiteDatabase d){
   d.execSQL("CREATE TABLE IF NOT EXISTS pacientes(id INTEGER PRIMARY KEY,nome TEXT,especie TEXT,raca TEXT,peso TEXT,tutor TEXT,telefone TEXT,baia TEXT,diagnostico TEXT,alergias TEXT,foto TEXT,fluido TEXT,status TEXT,admissao INTEGER,alta_ts INTEGER DEFAULT 0)");
   d.execSQL("CREATE TABLE IF NOT EXISTS vitais(id INTEGER PRIMARY KEY,paciente INTEGER,ts INTEGER,fc TEXT,fr TEXT,temp TEXT,mucosa TEXT,tpc TEXT,glicemia TEXT,obs TEXT)");
   d.execSQL("CREATE TABLE IF NOT EXISTS meds(id INTEGER PRIMARY KEY,paciente INTEGER,nome TEXT,dose TEXT,via TEXT,freq INTEGER,inicio INTEGER,proxima INTEGER,ativo INTEGER)");
   d.execSQL("CREATE TABLE IF NOT EXISTS doses(id INTEGER PRIMARY KEY,med INTEGER,paciente INTEGER,ts INTEGER)");
   d.execSQL("CREATE TABLE IF NOT EXISTS exames(id INTEGER PRIMARY KEY,paciente INTEGER,tipo TEXT,quando INTEGER,resultado TEXT,feito INTEGER)");
   d.execSQL("CREATE TABLE IF NOT EXISTS checklist(id INTEGER PRIMARY KEY,paciente INTEGER,item TEXT,feito INTEGER)");
   d.execSQL("CREATE TABLE IF NOT EXISTS catalogo(id INTEGER PRIMARY KEY,tipo TEXT,nome TEXT,extra TEXT,UNIQUE(tipo,nome,extra))");
   d.execSQL("CREATE TABLE IF NOT EXISTS complicacoes(id INTEGER PRIMARY KEY,paciente INTEGER,ts INTEGER,texto TEXT,gravidade TEXT,resolvida INTEGER)");
   d.execSQL("CREATE TABLE IF NOT EXISTS procedimentos(id INTEGER PRIMARY KEY,paciente INTEGER,nome TEXT,quando INTEGER,feito INTEGER,obs TEXT)");}
  public void onUpgrade(SQLiteDatabase d,int a,int b){
   criar(d);
   try{d.execSQL("ALTER TABLE pacientes ADD COLUMN alta_ts INTEGER DEFAULT 0");}catch(Exception e){}}
  void seed(){SQLiteDatabase w=getWritableDatabase();criar(w);
   String[][] especies={{"Cão",""},{"Gato",""},{"Coelho",""},{"Furão",""},{"Roedor",""},
    {"Ave silvestre",""},{"Psitacídeo (papagaio/calopsita)",""},{"Serpente",""},{"Lagarto",""},
    {"Quelônio (tartaruga/jabuti)",""},{"Primata",""},{"Marsupial (gambá/cuíca)",""},
    {"Equino",""},{"Bovino",""},{"Suíno",""},{"Caprino/Ovino",""},{"Outro silvestre",""},{"Outro",""}};
   for(String[] e:especies)ins(w,"especie",e[0],e[1]);
   String[][] racas={{"SRD","Cão"},{"Labrador","Cão"},{"Golden Retriever","Cão"},{"Poodle","Cão"},
    {"Bulldog Francês","Cão"},{"Shih Tzu","Cão"},{"Yorkshire","Cão"},{"Pastor Alemão","Cão"},{"Pinscher","Cão"},
    {"SRD","Gato"},{"Siamês","Gato"},{"Persa","Gato"},{"Maine Coon","Gato"},{"Bengal","Gato"},
    {"Calopsita","Psitacídeo (papagaio/calopsita)"},{"Papagaio-verdadeiro","Psitacídeo (papagaio/calopsita)"},
    {"Jabuti-piranga","Quelônio (tartaruga/jabuti)"},{"Tigre-d'água","Quelônio (tartaruga/jabuti)"},
    {"Jiboia","Serpente"},{"Corn snake","Serpente"},{"Iguana","Lagarto"},{"Teiú","Lagarto"}};
   for(String[] r:racas)ins(w,"raca",r[0],r[1]);
   for(String m:new String[]{"Dipirona","Meloxicam","Tramadol","Metadona","Cefalexina","Ceftriaxona",
    "Metronidazol","Omeprazol","Ondansetrona","Maropitant","Furosemida","Dexametasona","Prednisolona",
    "Insulina","Fluidoterapia RL","Fluidoterapia NaCl 0,9%"})ins(w,"medicamento",m,"");
   for(String p:new String[]{"Curativo","Troca de acesso venoso","Sondagem vesical","Sondagem nasogástrica",
    "Coleta de sangue","Aferir glicemia","Banho / higiene","Fisioterapia","Nebulização","Oxigenoterapia",
    "Pesagem","Alimentação assistida","Limpeza de ferida","Retirada de pontos"})ins(w,"procedimento",p,"");}
  void ins(SQLiteDatabase w,String tipo,String nome,String extra){
   ContentValues cv=new ContentValues();cv.put("tipo",tipo);cv.put("nome",nome);cv.put("extra",extra);
   w.insertWithOnConflict("catalogo",null,cv,SQLiteDatabase.CONFLICT_IGNORE);}}
}

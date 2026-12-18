package br.vetplantao.app;
import android.app.*;import android.content.*;import android.database.*;import android.database.sqlite.*;
import android.graphics.*;import android.net.Uri;import android.os.*;import android.provider.MediaStore;
import android.text.InputType;import android.view.*;import android.widget.*;
import java.io.*;import java.text.SimpleDateFormat;import java.util.*;

public class MainActivity extends Activity{
 Db db; LinearLayout root; int pacienteAtual=-1; String fotoTemp="";
 static final int TEAL=0xFF00695C,BG=0xFFF4F7F5,CARD=0xFFFFFFFF,INK=0xFF1E2A26,MUT=0xFF5F726B,RED=0xFFC62828,AMB=0xFFEF6C00,GRN=0xFF2E7D32;
 static final String[] CHECK={"Identificação e pulseira conferidas","Peso aferido e registrado","Acesso venoso pérvio / cateter fixado","Sinais vitais iniciais (FC, FR, T°, mucosas, TPC)","Glicemia aferida","Fluidoterapia instalada e taxa conferida","Medicações prescritas e horários lançados","Exames solicitados/coletados","Baia identificada (nome + tutor)","Tutor orientado e telefone confirmado","Alergias perguntadas e registradas","Jejum/alimentação definidos"};
 public void onCreate(Bundle b){super.onCreate(b);db=new Db(this);
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
  ScrollView sv=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);
  root.setPadding(dp(16),dp(16),dp(16),dp(32));root.setBackgroundColor(BG);sv.addView(root);setContentView(sv);
  reagendarTudo();telaPacientes();}
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 TextView tv(String s,int sz,int cor,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sz);t.setTextColor(cor);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setPadding(0,dp(2),0,dp(2));return t;}
 Button btn(String s,int cor){Button b=new Button(this);b.setText(s);b.setTextColor(0xFFFFFFFF);b.setBackgroundColor(cor);b.setAllCaps(false);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.setMargins(0,dp(6),0,dp(6));b.setLayoutParams(p);return b;}
 LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setBackgroundColor(CARD);c.setPadding(dp(14),dp(12),dp(14),dp(12));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(6));c.setLayoutParams(p);root.addView(c);return c;}
 EditText campo(LinearLayout pai,String hint,String valor,boolean numero){EditText e=new EditText(this);e.setHint(hint);e.setText(valor==null?"":valor);
  if(numero)e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);pai.addView(e);return e;}
 String fmt(long ts){return new SimpleDateFormat("dd/MM HH:mm",new Locale("pt","BR")).format(new Date(ts));}
 String hora(long ts){return new SimpleDateFormat("HH:mm",new Locale("pt","BR")).format(new Date(ts));}
 double num(String s){try{return Double.parseDouble(s.replace(",","."));}catch(Exception e){return 0;}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

 // ---------- lista de pacientes ----------
 void telaPacientes(){pacienteAtual=-1;root.removeAllViews();
  root.addView(tv("🐾 VetPlantão",26,TEAL,true));
  root.addView(tv("Internação • "+fmt(System.currentTimeMillis()),14,MUT,false));
  Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM pacientes WHERE status='internado' ORDER BY baia,nome",null);
  if(c.getCount()==0)root.addView(tv("Nenhum paciente internado. Toque em + Novo paciente.",15,MUT,false));
  while(c.moveToNext()){final int id=c.getInt(0);LinearLayout k=card();
   LinearLayout linha=new LinearLayout(this);linha.setOrientation(0);
   ImageView iv=fotoView(c.getString(10),64);linha.addView(iv);
   LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setPadding(dp(12),0,0,0);
   col.addView(tv(c.getString(1)+"  •  Baia "+c.getString(7),18,INK,true));
   col.addView(tv(c.getString(2)+" "+c.getString(3)+" • "+c.getString(4)+" kg • Tutor: "+c.getString(5),14,MUT,false));
   col.addView(tv("Dx: "+c.getString(8),14,INK,false));
   String prox=proximaDose(id);if(!prox.isEmpty())col.addView(tv("💊 "+prox,14,AMB,true));
   linha.addView(col);k.addView(linha);
   k.setOnClickListener(v->telaPaciente(id));}
  c.close();
  Button novo=btn("+ Novo paciente",TEAL);novo.setOnClickListener(v->formPaciente(-1));root.addView(novo);
  Button plantao=btn("📋 Passagem de plantão (.txt / WhatsApp)",0xFF37474F);plantao.setOnClickListener(v->telaPlantao());root.addView(plantao);
  Button altas=btn("Altas / histórico",0xFF78909C);altas.setOnClickListener(v->telaAltas());root.addView(altas);
  root.addView(tv("Referência rápida — Cão: FC 60–140, FR 10–30, T° 37,5–39,2°C • Gato: FC 140–220, FR 20–42, T° 37,8–39,2°C • TPC <2s • Glicemia 70–150 mg/dL",12,MUT,false));}
 ImageView fotoView(String path,int tam){ImageView iv=new ImageView(this);
  iv.setLayoutParams(new LinearLayout.LayoutParams(dp(tam),dp(tam)));iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
  if(path!=null&&!path.isEmpty()&&new File(path).exists())iv.setImageBitmap(BitmapFactory.decodeFile(path));
  else iv.setImageResource(android.R.drawable.ic_menu_gallery);return iv;}
 String proximaDose(int pid){Cursor c=db.getReadableDatabase().rawQuery(
  "SELECT nome,proxima FROM meds WHERE paciente=? AND ativo=1 ORDER BY proxima LIMIT 1",new String[]{""+pid});
  String s="";if(c.moveToFirst()){long p=c.getLong(1);s=c.getString(0)+" às "+hora(p)+(p<System.currentTimeMillis()?" ⚠️ ATRASADA":"");}c.close();return s;}

 void telaAltas(){root.removeAllViews();root.addView(tv("Altas",24,TEAL,true));
  Cursor c=db.getReadableDatabase().rawQuery("SELECT id,nome,especie,baia FROM pacientes WHERE status!='internado' ORDER BY id DESC",null);
  while(c.moveToNext()){final int id=c.getInt(0);LinearLayout k=card();
   k.addView(tv(c.getString(1)+" • "+c.getString(2)+" • Baia "+c.getString(3),16,INK,true));
   k.setOnClickListener(v->telaPaciente(id));}c.close();
  Button v=btn("← Voltar",TEAL);v.setOnClickListener(x->telaPacientes());root.addView(v);}

 // ---------- novo/editar paciente ----------
 void formPaciente(int id){root.removeAllViews();fotoTemp="";
  root.addView(tv(id<0?"Novo paciente":"Editar paciente",24,TEAL,true));
  String[] v=new String[12];Arrays.fill(v,"");
  if(id>=0){Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM pacientes WHERE id=?",new String[]{""+id});
   if(c.moveToFirst())for(int i=1;i<12;i++)v[i]=c.getString(i)==null?"":c.getString(i);c.close();fotoTemp=v[10];}
  LinearLayout k=card();
  EditText nome=campo(k,"Nome do paciente *",v[1],false);
  Spinner esp=new Spinner(this);esp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Cão","Gato","Outro"}));
  esp.setSelection(v[2].equals("Gato")?1:v[2].equals("Outro")?2:0);k.addView(esp);
  EditText raca=campo(k,"Raça",v[3],false),peso=campo(k,"Peso (kg)",v[4],true),
   tutor=campo(k,"Tutor",v[5],false),tel=campo(k,"Telefone do tutor",v[6],false),
   baia=campo(k,"Baia de internação (ex.: 03)",v[7],false),dx=campo(k,"Diagnóstico / motivo",v[8],false),
   alerg=campo(k,"Alergias",v[9],false),fluido=campo(k,"Fluidoterapia (ex.: RL 20 ml/h)",v[11],false);
  Button foto=btn("📷 Foto do paciente",0xFF546E7A);
  foto.setOnClickListener(x->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");startActivityForResult(i,7);});
  k.addView(foto);
  Button salvar=btn("Salvar e admitir",TEAL);
  salvar.setOnClickListener(x->{if(nome.getText().toString().trim().isEmpty()){toast("Informe o nome");return;}
   ContentValues cv=new ContentValues();cv.put("nome",nome.getText().toString().trim());
   cv.put("especie",esp.getSelectedItem().toString());cv.put("raca",raca.getText().toString());
   cv.put("peso",peso.getText().toString());cv.put("tutor",tutor.getText().toString());
   cv.put("telefone",tel.getText().toString());cv.put("baia",baia.getText().toString());
   cv.put("diagnostico",dx.getText().toString());cv.put("alergias",alerg.getText().toString());
   cv.put("foto",fotoTemp);cv.put("fluido",fluido.getText().toString());
   SQLiteDatabase w=db.getWritableDatabase();int pid=id;
   if(id<0){cv.put("status","internado");cv.put("admissao",System.currentTimeMillis());pid=(int)w.insert("pacientes",null,cv);
    for(String item:CHECK){ContentValues cc=new ContentValues();cc.put("paciente",pid);cc.put("item",item);cc.put("feito",0);w.insert("checklist",null,cc);}
    toast("Paciente admitido — checklist criada ✅");}
   else w.update("pacientes",cv,"id=?",new String[]{""+id});
   telaPaciente(pid);});
  root.addView(salvar);
  Button vol=btn("← Voltar",0xFF78909C);vol.setOnClickListener(x->{if(id<0)telaPacientes();else telaPaciente(id);});root.addView(vol);}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
  if(req==7&&res==RESULT_OK&&data!=null){try{Uri u=data.getData();
   File f=new File(getFilesDir(),"foto_"+System.currentTimeMillis()+".jpg");
   InputStream in=getContentResolver().openInputStream(u);FileOutputStream out=new FileOutputStream(f);
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);in.close();out.close();
   fotoTemp=f.getAbsolutePath();toast("Foto anexada 📷");}catch(Exception e){toast("Não consegui anexar a foto");}}}

 // ---------- prontuário ----------
 void telaPaciente(int id){pacienteAtual=id;root.removeAllViews();
  Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM pacientes WHERE id=?",new String[]{""+id});
  if(!c.moveToFirst()){c.close();telaPacientes();return;}
  String nome=c.getString(1),esp=c.getString(2);
  LinearLayout cab=card();LinearLayout linha=new LinearLayout(this);linha.setOrientation(0);
  linha.addView(fotoView(c.getString(10),88));
  LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setPadding(dp(12),0,0,0);
  col.addView(tv(nome+" • Baia "+c.getString(7),21,INK,true));
  col.addView(tv(esp+" "+c.getString(3)+" • "+c.getString(4)+" kg",15,MUT,false));
  col.addView(tv("Tutor: "+c.getString(5)+" "+c.getString(6),14,MUT,false));
  col.addView(tv("Dx: "+c.getString(8),15,INK,false));
  if(!c.getString(9).isEmpty())col.addView(tv("⚠️ Alergias: "+c.getString(9),14,RED,true));
  if(!c.getString(11).isEmpty())col.addView(tv("💧 Fluido: "+c.getString(11),14,TEAL,false));
  col.addView(tv("Admissão: "+fmt(c.getLong(13))+" • "+c.getString(12),13,MUT,false));
  linha.addView(col);cab.addView(linha);c.close();

  // sinais vitais
  root.addView(tv("Sinais vitais",19,TEAL,true));
  Cursor vt=db.getReadableDatabase().rawQuery("SELECT * FROM vitais WHERE paciente=? ORDER BY ts DESC LIMIT 6",new String[]{""+id});
  if(vt.getCount()==0)root.addView(tv("Nenhum registro ainda.",14,MUT,false));
  boolean primeiro=true;
  while(vt.moveToNext()){LinearLayout k=card();
   String linhaV=fmt(vt.getLong(2))+"  FC "+vt.getString(3)+"  FR "+vt.getString(4)+"  T° "+vt.getString(5)+"°C";
   k.addView(tv(linhaV,16,primeiro?INK:MUT,primeiro));
   k.addView(tv("Mucosas "+vt.getString(6)+" • TPC "+vt.getString(7)+"s • Glicemia "+vt.getString(8)+" mg/dL"+(vt.getString(9).isEmpty()?"":" • "+vt.getString(9)),14,MUT,false));
   String alerta=alertaVitais(esp,vt.getString(3),vt.getString(4),vt.getString(5),vt.getString(8));
   if(!alerta.isEmpty())k.addView(tv("⚠️ "+alerta,14,RED,true));
   primeiro=false;}vt.close();
  Button addV=btn("+ Lançar sinais vitais",TEAL);addV.setOnClickListener(x->formVitais(id,esp));root.addView(addV);

  // medicações
  root.addView(tv("Medicações",19,TEAL,true));
  Cursor m=db.getReadableDatabase().rawQuery("SELECT * FROM meds WHERE paciente=? AND ativo=1 ORDER BY proxima",new String[]{""+id});
  if(m.getCount()==0)root.addView(tv("Nenhuma medicação programada.",14,MUT,false));
  while(m.moveToNext()){final int mid=m.getInt(0);final long prox=m.getLong(7);final int freq=m.getInt(6);
   LinearLayout k=card();
   k.addView(tv("💊 "+m.getString(2)+" "+m.getString(3)+" "+m.getString(4)+" • de "+freq+"/"+freq+"h",16,INK,true));
   k.addView(tv("Próxima dose: "+fmt(prox)+(prox<System.currentTimeMillis()?" ⚠️ ATRASADA":""),15,prox<System.currentTimeMillis()?RED:AMB,true));
   Button dar=btn("✅ Administrar agora",GRN);
   dar.setOnClickListener(x->{long agora=System.currentTimeMillis();long nova=prox;
    while(nova<=agora)nova+=freq*3600000L;
    ContentValues cv=new ContentValues();cv.put("proxima",nova);
    db.getWritableDatabase().update("meds",cv,"id=?",new String[]{""+mid});
    ContentValues d=new ContentValues();d.put("med",mid);d.put("paciente",id);d.put("ts",agora);
    db.getWritableDatabase().insert("doses",null,d);agendar(mid);
    toast("Dose registrada. Próxima: "+fmt(nova));telaPaciente(id);});
   k.addView(dar);
   Button parar=btn("Suspender medicação",0xFFB0BEC5);
   parar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("ativo",0);
    db.getWritableDatabase().update("meds",cv,"id=?",new String[]{""+mid});telaPaciente(id);});
   k.addView(parar);}m.close();
  Button addM=btn("+ Nova medicação (horários automáticos)",TEAL);addM.setOnClickListener(x->formMed(id));root.addView(addM);

  // exames
  root.addView(tv("Exames",19,TEAL,true));
  Cursor ex=db.getReadableDatabase().rawQuery("SELECT * FROM exames WHERE paciente=? ORDER BY quando",new String[]{""+id});
  while(ex.moveToNext()){final int eid=ex.getInt(0);LinearLayout k=card();
   k.addView(tv((ex.getInt(5)==1?"✅ ":"🕐 ")+ex.getString(2)+" • "+fmt(ex.getLong(3)),15,INK,false));
   if(!ex.getString(4).isEmpty())k.addView(tv(ex.getString(4),14,MUT,false));
   if(ex.getInt(5)==0){Button feito=btn("Marcar feito / lançar resultado",0xFF546E7A);
    feito.setOnClickListener(x->formResultado(eid,id));k.addView(feito);}}ex.close();
  Button addE=btn("+ Agendar exame",TEAL);addE.setOnClickListener(x->formExame(id));root.addView(addE);

  // checklist
  root.addView(tv("Checklist de admissão",19,TEAL,true));
  Cursor ck=db.getReadableDatabase().rawQuery("SELECT * FROM checklist WHERE paciente=? ORDER BY id",new String[]{""+id});
  while(ck.moveToNext()){final int cid=ck.getInt(0);CheckBox cb=new CheckBox(this);
   cb.setText(ck.getString(2));cb.setTextSize(15);cb.setChecked(ck.getInt(3)==1);
   cb.setOnCheckedChangeListener((b,sel)->{ContentValues cv=new ContentValues();cv.put("feito",sel?1:0);
    db.getWritableDatabase().update("checklist",cv,"id=?",new String[]{""+cid});});
   root.addView(cb);}ck.close();

  Button edit=btn("Editar paciente / foto",0xFF546E7A);edit.setOnClickListener(x->formPaciente(id));root.addView(edit);
  Button alta=btn("Dar alta",AMB);alta.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("status","alta");
   db.getWritableDatabase().update("pacientes",cv,"id=?",new String[]{""+id});toast("Alta registrada 🏠");telaPacientes();});root.addView(alta);
  Button vol=btn("← Pacientes",TEAL);vol.setOnClickListener(x->telaPacientes());root.addView(vol);}

 String alertaVitais(String esp,String fcS,String frS,String tS,String gS){
  double fc=num(fcS),fr=num(frS),t=num(tS),g=num(gS);StringBuilder s=new StringBuilder();
  boolean gato=esp.equals("Gato");
  if(fc>0&&(fc<(gato?140:60)||fc>(gato?220:140)))s.append("FC fora da faixa. ");
  if(fr>0&&(fr<(gato?20:10)||fr>(gato?42:30)))s.append("FR fora da faixa. ");
  if(t>0&&(t<37.5||t>39.2))s.append("Temperatura fora da faixa. ");
  if(g>0&&(g<70||g>150))s.append("Glicemia fora da faixa. ");
  return s.toString().trim();}

 void formVitais(int id,String esp){root.removeAllViews();
  root.addView(tv("Sinais vitais — "+esp,22,TEAL,true));
  root.addView(tv(esp.equals("Gato")?"Normal gato: FC 140–220 • FR 20–42 • T° 37,8–39,2":"Normal cão: FC 60–140 • FR 10–30 • T° 37,5–39,2",13,MUT,false));
  LinearLayout k=card();
  EditText fc=campo(k,"FC (bpm)",null,true),fr=campo(k,"FR (mpm)",null,true),temp=campo(k,"Temperatura (°C)",null,true);
  Spinner muc=new Spinner(this);muc.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
   new String[]{"Rosadas","Pálidas","Congestas","Ictéricas","Cianóticas"}));k.addView(muc);
  EditText tpc=campo(k,"TPC (segundos)",null,true),gli=campo(k,"Glicemia (mg/dL)",null,true),obs=campo(k,"Observações (dor, apetite, urina, fezes...)",null,false);
  Button salvar=btn("Salvar lançamento",TEAL);
  salvar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("paciente",id);
   cv.put("ts",System.currentTimeMillis());cv.put("fc",fc.getText().toString());cv.put("fr",fr.getText().toString());
   cv.put("temp",temp.getText().toString());cv.put("mucosa",muc.getSelectedItem().toString());
   cv.put("tpc",tpc.getText().toString());cv.put("glicemia",gli.getText().toString());cv.put("obs",obs.getText().toString());
   db.getWritableDatabase().insert("vitais",null,cv);
   String a=alertaVitais(esp,fc.getText().toString(),fr.getText().toString(),temp.getText().toString(),gli.getText().toString());
   toast(a.isEmpty()?"Vitais dentro da faixa ✅":"⚠️ "+a);telaPaciente(id);});
  root.addView(salvar);
  Button vol=btn("← Voltar",0xFF78909C);vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}

 void formMed(int id){root.removeAllViews();root.addView(tv("Nova medicação",22,TEAL,true));
  LinearLayout k=card();
  EditText nome=campo(k,"Medicamento * (ex.: Dipirona)",null,false),dose=campo(k,"Dose (ex.: 25 mg/kg = 0,5 ml)",null,false);
  Spinner via=new Spinner(this);via.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
   new String[]{"IV","IM","SC","VO","Tópico","Inalação"}));k.addView(via);
  Spinner freq=new Spinner(this);freq.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
   new String[]{"de 4/4h","de 6/6h","de 8/8h","de 12/12h","de 24/24h","dose única"}));freq.setSelection(2);k.addView(freq);
  EditText emHoras=campo(k,"Primeira dose em quantas horas? (0 = agora)", "0",true);
  Button salvar=btn("Programar + lembrete 🔔",TEAL);
  salvar.setOnClickListener(x->{if(nome.getText().toString().trim().isEmpty()){toast("Informe o medicamento");return;}
   int[] horas={4,6,8,12,24,24};int f=horas[freq.getSelectedItemPosition()];
   long prox=System.currentTimeMillis()+(long)(num(emHoras.getText().toString())*3600000);
   ContentValues cv=new ContentValues();cv.put("paciente",id);cv.put("nome",nome.getText().toString().trim());
   cv.put("dose",dose.getText().toString());cv.put("via",via.getSelectedItem().toString());
   cv.put("freq",f);cv.put("inicio",System.currentTimeMillis());cv.put("proxima",prox);cv.put("ativo",1);
   long mid=db.getWritableDatabase().insert("meds",null,cv);agendar((int)mid);
   toast("Programado. Dose às "+fmt(prox)+" 🔔");telaPaciente(id);});
  root.addView(salvar);
  Button vol=btn("← Voltar",0xFF78909C);vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}

 void formExame(int id){root.removeAllViews();root.addView(tv("Agendar exame",22,TEAL,true));
  LinearLayout k=card();
  Spinner tipo=new Spinner(this);tipo.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
   new String[]{"Hemograma","Bioquímico (ureia/creatinina/ALT)","Glicemia seriada","Ultrassom","Raio-X","Urinálise","Lactato","Gasometria","Outro"}));k.addView(tipo);
  EditText emHoras=campo(k,"Em quantas horas? (ex.: 2)","2",true);
  Button salvar=btn("Agendar",TEAL);
  salvar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("paciente",id);
   cv.put("tipo",tipo.getSelectedItem().toString());
   cv.put("quando",System.currentTimeMillis()+(long)(num(emHoras.getText().toString())*3600000));
   cv.put("resultado","");cv.put("feito",0);db.getWritableDatabase().insert("exames",null,cv);
   toast("Exame agendado 🕐");telaPaciente(id);});
  root.addView(salvar);
  Button vol=btn("← Voltar",0xFF78909C);vol.setOnClickListener(x->telaPaciente(id));root.addView(vol);}

 void formResultado(int eid,int pid){root.removeAllViews();root.addView(tv("Resultado do exame",22,TEAL,true));
  LinearLayout k=card();EditText res=campo(k,"Resultado / observação",null,false);
  Button salvar=btn("Salvar",TEAL);
  salvar.setOnClickListener(x->{ContentValues cv=new ContentValues();cv.put("feito",1);cv.put("resultado",res.getText().toString());
   db.getWritableDatabase().update("exames",cv,"id=?",new String[]{""+eid});telaPaciente(pid);});
  root.addView(salvar);}

 // ---------- passagem de plantão ----------
 String textoPlantao(){StringBuilder s=new StringBuilder();
  s.append("🐾 PASSAGEM DE PLANTÃO — INTERNAÇÃO\n").append(fmt(System.currentTimeMillis())).append("\n");
  Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM pacientes WHERE status='internado' ORDER BY baia,nome",null);
  if(c.getCount()==0)s.append("\nSem pacientes internados.\n");
  while(c.moveToNext()){int id=c.getInt(0);
   s.append("\n━━━━━━━━━━━━━━\n");
   s.append("Baia ").append(c.getString(7)).append(" — ").append(c.getString(1))
    .append(" (").append(c.getString(2)).append(" ").append(c.getString(3)).append(", ").append(c.getString(4)).append(" kg)\n");
   s.append("Tutor: ").append(c.getString(5)).append(" ").append(c.getString(6)).append("\n");
   s.append("Dx: ").append(c.getString(8)).append("\n");
   if(!c.getString(9).isEmpty())s.append("⚠️ Alergias: ").append(c.getString(9)).append("\n");
   if(!c.getString(11).isEmpty())s.append("💧 Fluido: ").append(c.getString(11)).append("\n");
   Cursor vt=db.getReadableDatabase().rawQuery("SELECT * FROM vitais WHERE paciente=? ORDER BY ts DESC LIMIT 1",new String[]{""+id});
   if(vt.moveToFirst()){s.append("Vitais ").append(hora(vt.getLong(2))).append(": FC ").append(vt.getString(3))
     .append(" FR ").append(vt.getString(4)).append(" T° ").append(vt.getString(5))
     .append(" mucosas ").append(vt.getString(6)).append(" TPC ").append(vt.getString(7))
     .append(" glic ").append(vt.getString(8));
    if(!vt.getString(9).isEmpty())s.append(" • ").append(vt.getString(9));s.append("\n");
    String a=alertaVitais(c.getString(2),vt.getString(3),vt.getString(4),vt.getString(5),vt.getString(8));
    if(!a.isEmpty())s.append("⚠️ ").append(a).append("\n");}vt.close();
   Cursor m=db.getReadableDatabase().rawQuery("SELECT * FROM meds WHERE paciente=? AND ativo=1 ORDER BY proxima",new String[]{""+id});
   while(m.moveToNext())s.append("💊 ").append(m.getString(2)).append(" ").append(m.getString(3)).append(" ")
     .append(m.getString(4)).append(" ").append(m.getInt(6)).append("/").append(m.getInt(6))
     .append("h — próxima ").append(fmt(m.getLong(7))).append("\n");m.close();
   Cursor ex=db.getReadableDatabase().rawQuery("SELECT * FROM exames WHERE paciente=? AND feito=0 ORDER BY quando",new String[]{""+id});
   while(ex.moveToNext())s.append("🕐 Exame pendente: ").append(ex.getString(2)).append(" ").append(fmt(ex.getLong(3))).append("\n");ex.close();
   Cursor ck=db.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM checklist WHERE paciente=? AND feito=0",new String[]{""+id});
   if(ck.moveToFirst()&&ck.getInt(0)>0)s.append("☑️ Checklist: ").append(ck.getInt(0)).append(" itens pendentes\n");ck.close();}
  c.close();s.append("\nBom plantão! 🐾");return s.toString();}
 void telaPlantao(){root.removeAllViews();root.addView(tv("Passagem de plantão",24,TEAL,true));
  final String texto=textoPlantao();
  LinearLayout k=card();TextView t=tv(texto,14,INK,false);t.setTextIsSelectable(true);k.addView(t);
  Button copiar=btn("📋 Copiar (colar no WhatsApp)",TEAL);
  copiar.setOnClickListener(x->{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
   cm.setPrimaryClip(ClipData.newPlainText("plantao",texto));toast("Copiado! Cola no grupo 📋");});root.addView(copiar);
  Button compartilhar=btn("Compartilhar no WhatsApp",GRN);
  compartilhar.setOnClickListener(x->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
   i.putExtra(Intent.EXTRA_TEXT,texto);startActivity(Intent.createChooser(i,"Passagem de plantão"));});root.addView(compartilhar);
  Button salvar=btn("Salvar arquivo .txt",0xFF546E7A);
  salvar.setOnClickListener(x->{try{File dir=new File(getExternalFilesDir(null),"plantao");dir.mkdirs();
    String nome="plantao-"+new SimpleDateFormat("yyyyMMdd-HHmm").format(new Date())+".txt";
    File f=new File(dir,nome);FileWriter w=new FileWriter(f);w.write(texto);w.close();
    toast("Salvo: "+f.getAbsolutePath());}catch(Exception e){toast("Erro ao salvar");}});root.addView(salvar);
  Button vol=btn("← Pacientes",TEAL);vol.setOnClickListener(x->telaPacientes());root.addView(vol);}

 // ---------- lembretes ----------
 void agendar(int mid){Cursor c=db.getReadableDatabase().rawQuery(
   "SELECT m.nome,m.dose,m.via,m.proxima,p.nome,p.baia FROM meds m JOIN pacientes p ON p.id=m.paciente WHERE m.id=? AND m.ativo=1",
   new String[]{""+mid});
  if(c.moveToFirst()){long quando=c.getLong(3);
   Intent i=new Intent(this,LembreteReceiver.class);
   i.putExtra("titulo","💊 "+c.getString(4)+" (Baia "+c.getString(5)+")");
   i.putExtra("texto",c.getString(0)+" "+c.getString(1)+" "+c.getString(2));
   PendingIntent pi=PendingIntent.getBroadcast(this,mid,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
   if(quando>System.currentTimeMillis())am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,quando,pi);}c.close();}
 void reagendarTudo(){Cursor c=db.getReadableDatabase().rawQuery("SELECT id FROM meds WHERE ativo=1",null);
  while(c.moveToNext())agendar(c.getInt(0));c.close();}

 static class Db extends SQLiteOpenHelper{Db(Context c){super(c,"vetplantao.db",null,1);}
  public void onCreate(SQLiteDatabase d){
   d.execSQL("CREATE TABLE pacientes(id INTEGER PRIMARY KEY,nome TEXT,especie TEXT,raca TEXT,peso TEXT,tutor TEXT,telefone TEXT,baia TEXT,diagnostico TEXT,alergias TEXT,foto TEXT,fluido TEXT,status TEXT,admissao INTEGER)");
   d.execSQL("CREATE TABLE vitais(id INTEGER PRIMARY KEY,paciente INTEGER,ts INTEGER,fc TEXT,fr TEXT,temp TEXT,mucosa TEXT,tpc TEXT,glicemia TEXT,obs TEXT)");
   d.execSQL("CREATE TABLE meds(id INTEGER PRIMARY KEY,paciente INTEGER,nome TEXT,dose TEXT,via TEXT,freq INTEGER,inicio INTEGER,proxima INTEGER,ativo INTEGER)");
   d.execSQL("CREATE TABLE doses(id INTEGER PRIMARY KEY,med INTEGER,paciente INTEGER,ts INTEGER)");
   d.execSQL("CREATE TABLE exames(id INTEGER PRIMARY KEY,paciente INTEGER,tipo TEXT,quando INTEGER,resultado TEXT,feito INTEGER)");
   d.execSQL("CREATE TABLE checklist(id INTEGER PRIMARY KEY,paciente INTEGER,item TEXT,feito INTEGER)");}
  public void onUpgrade(SQLiteDatabase d,int a,int b){}}
}

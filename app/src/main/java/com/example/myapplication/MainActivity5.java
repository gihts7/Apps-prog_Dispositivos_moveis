package com.example.myapplication;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import org.json.*;
import java.util.Calendar;
public class MainActivity5 extends AppCompatActivity {
 private EditText nome,dG,vG,dD,vD,anoRef,metaRef;
 private Spinner mesRef; private TextView avisoMeta;
 private static final String[] MESES={"Janeiro","Fevereiro","Março","Abril","Maio","Junho","Julho","Agosto","Setembro","Outubro","Novembro","Dezembro"};
 private TextView dataG,dataD;
 private Spinner catG,catD;
 private Button btnG,btnD;
 private PizzaView pizza;
 private LinearLayout listG,listD;
 private TextView totalG,totalD,resG,resD,saldo,resPend,saldoPrev;
 private View rowPend;
 private JSONArray ganhos=new JSONArray(),gastos=new JSONArray();
 private long id=System.currentTimeMillis();
 private long criada=0;private boolean edit=false;
 private boolean fixada=false;private long fixadaEm=0;
 // data escolhida para o próximo lançamento e posição do item que está sendo editado (-1 = nenhum)
 private long diaG=System.currentTimeMillis(),diaD=System.currentTimeMillis();
 private int editG=-1,editD=-1;

 @Override protected void onCreate(Bundle b){
   super.onCreate(b);
   EdgeToEdge.enable(this);
   setContentView(R.layout.activity_main5);
   VisualHelper.aplicarBarrasSistema(findViewById(R.id.main));
   VisualHelper.instalarToque(findViewById(R.id.main));

   nome=findViewById(R.id.edtNomePlanilha);
   mesRef=findViewById(R.id.spnMesReferencia); anoRef=findViewById(R.id.edtAnoReferencia); metaRef=findViewById(R.id.edtMetaSaldo); avisoMeta=findViewById(R.id.txtAvisoMeta);
   mesRef.setAdapter(Tema.adaptador(this,MESES));
   Calendar hoje=Calendar.getInstance(); mesRef.setSelection(hoje.get(Calendar.MONTH)); anoRef.setText(String.valueOf(hoje.get(Calendar.YEAR)));
   metaRef.addTextChangedListener(new MascaraDinheiro(metaRef,this::totals));
   dG=findViewById(R.id.edtDescricaoGanho);
   vG=findViewById(R.id.edtValorGanho);
   dD=findViewById(R.id.edtDescricaoGasto);
   vD=findViewById(R.id.edtValorGasto);
   dataG=findViewById(R.id.txtDataGanho);
   dataD=findViewById(R.id.txtDataGasto);
   catG=findViewById(R.id.spnCategoriaGanho);
   catD=findViewById(R.id.spnCategoriaGasto);
   btnG=findViewById(R.id.btnAdicionarGanho);
   btnD=findViewById(R.id.btnAdicionarGasto);
   pizza=findViewById(R.id.pizzaGastos);
   listG=findViewById(R.id.listaGanhos);
   listD=findViewById(R.id.listaGastos);
   totalG=findViewById(R.id.txtTotalGanhos);
   totalD=findViewById(R.id.txtTotalGastos);
   resG=findViewById(R.id.txtResumoGanhos);
   resD=findViewById(R.id.txtResumoGastos);
   saldo=findViewById(R.id.txtSaldoFinal);
   resPend=findViewById(R.id.txtResumoPendentes);
   rowPend=findViewById(R.id.rowResumoPendentes);
   saldoPrev=findViewById(R.id.txtSaldoPrevisto);

 vG.addTextChangedListener(new MascaraDinheiro(vG));
 vD.addTextChangedListener(new MascaraDinheiro(vD));
 preparar(catG,Categorias.GANHOS);
 preparar(catD,Categorias.GASTOS);
 setDia(true,diaG);
 setDia(false,diaD);
 dataG.setOnClickListener(v->escolherData(true));
 dataD.setOnClickListener(v->escolherData(false));
 btnG.setOnClickListener(v->add(true));
 btnD.setOnClickListener(v->add(false));
 findViewById(R.id.btnCriarPlanilha).setOnClickListener(v->save());
 findViewById(R.id.btnCancelarPlanilha).setOnClickListener(v->finish());
   findViewById(R.id.btnDespesaRecorrente).setOnClickListener(v->dialogRecorrente());
   findViewById(R.id.btnEncerrarRecorrencia).setOnClickListener(v->dialogEncerrarRecorrencia());
 String old=getIntent().getStringExtra("planilha_json");
 if(old!=null)load(old);
 totals();}

 private void load(String s){
   try{
     JSONObject p=new JSONObject(s);
     id=p.optLong("id",id);
     criada=RelatorioPdf.criadaEm(p);
     fixada=p.optBoolean("fixada",false);
     fixadaEm=p.optLong("fixadaEm",0);
     edit=true;
     nome.setText(p.optString("nome"));
     int mr=p.optInt("mesReferencia",Calendar.getInstance().get(Calendar.MONTH)+1); if(mr>=1&&mr<=12)mesRef.setSelection(mr-1);
     anoRef.setText(String.valueOf(p.optInt("anoReferencia",Calendar.getInstance().get(Calendar.YEAR))));
     long meta=p.optLong("metaCentavos",0); if(meta>0)metaRef.setText(Dinheiro.paraCampo(meta));
     ganhos=p.optJSONArray("ganhos");
     gastos=p.optJSONArray("gastos");
     if(ganhos==null)ganhos=new JSONArray();
     if(gastos==null)gastos=new JSONArray();
     render(true);render(false);
   }
   catch(JSONException e){
     Toast.makeText(this,"Erro ao abrir planilha",0).show();
   }
 }

 // ---------------------------------------------------------------- data e categoria

 private void preparar(Spinner sp,String[] opcoes){
   sp.setAdapter(Tema.adaptador(this,opcoes));
 }

 private void selecionar(Spinner sp,String[] opcoes,String valor){
   int pos=opcoes.length-1; // "Outros"
   for(int i=0;i<opcoes.length;i++){
     if(opcoes[i].equalsIgnoreCase(valor)){
       pos=i;
       break;
     }
   }
   sp.setSelection(pos);
 }

 private void escolherData(boolean gain){
   Calendar c=Calendar.getInstance();
   c.setTimeInMillis(gain?diaG:diaD);
   new DatePickerDialog(this,(view,ano,mes,dia)->{
     Calendar n=Calendar.getInstance();
     n.set(ano,mes,dia,12,0,0);
     setDia(gain,n.getTimeInMillis());
   },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
 }

 private void setDia(boolean gain,long t){
   if(gain){
     diaG=t;
     dataG.setText(Categorias.formatarDia(t));
   }
   else{
     diaD=t;
     dataD.setText(Categorias.formatarDia(t));
   }
 }

 // ---------------------------------------------------------------- adicionar / editar item

 private void add(boolean gain){
   EditText desc=gain?dG:dD,val=gain?vG:vD;
   String n=desc.getText().toString().trim(),raw=val.getText().toString().trim();
   if(n.isEmpty()){
     desc.setError("Informe a descrição");
     return;
   }
   if(raw.isEmpty()){
     val.setError("Informe o valor");
     return;
   }
   long amount;
   try{
     amount=Dinheiro.parse(raw);
   }
   catch(Exception e){
     val.setError("Valor inválido. Ex.: 1.234,56");
     return;
   }
   if(amount<=0){
     val.setError("Use um valor maior que zero");
     return;
   }
   JSONArray lista=gain?ganhos:gastos;
   int pos=gain?editG:editD;
   try{
     JSONObject item=new JSONObject();
     item.put("descricao",n);
     item.put("centavos",amount);
     item.put("data",gain?diaG:diaD);
     item.put("categoria",String.valueOf((gain?catG:catD).getSelectedItem()));
     if(!gain)item.put("pago",true);
     if(pos>=0&&pos<lista.length())lista.put(pos,item); // editando: troca o item
     else lista.put(item);                              // novo item
   }
   catch(JSONException ignored){
   }
   cancelarEdicao(gain);
   render(gain);
   totals();
 }

 // toque num item da lista: carrega nos campos para editar (tocar de novo cancela)
 private void editar(boolean gain,int index){
   if((gain?editG:editD)==index){
     cancelarEdicao(gain);
     render(gain);
     return;
   }
   JSONObject item=(gain?ganhos:gastos).optJSONObject(index);
   if(item==null)return;
   EditText desc=gain?dG:dD,val=gain?vG:vD;
   desc.setText(item.optString("descricao"));
   val.setText(Dinheiro.paraCampo(Dinheiro.centavos(item)));
   long d=item.optLong("data",0);
   setDia(gain,d>0?d:System.currentTimeMillis());
   selecionar(gain?catG:catD,gain?Categorias.GANHOS:Categorias.GASTOS,Categorias.doItem(item));
   if(gain)editG=index;
   else editD=index;
   (gain?btnG:btnD).setText("✓ Salvar alteração");
   render(gain);
   desc.requestFocus();
   desc.setSelection(desc.length());
   Toast.makeText(this,"Editando item. Toque nele de novo para cancelar.",Toast.LENGTH_SHORT).show();
 }

 // limpa os campos e volta o botão para "Adicionar"
 private void cancelarEdicao(boolean gain){
   if(gain)editG=-1;
   else editD=-1;
   (gain?dG:dD).setText("");
   (gain?vG:vD).setText("");
   (gain?btnG:btnD).setText(gain?"+ Adicionar ganho":"+ Adicionar gasto");
 }

 private void render(boolean gain){
   LinearLayout box=gain?listG:listD;
   JSONArray data=gain?ganhos:gastos;
   int emEdicao=gain?editG:editD;
   box.removeAllViews();
   for(int i=0;i<data.length();i++){
     final int index=i;
     JSONObject item=data.optJSONObject(i);
     if(item==null || item.optBoolean("excluida",false))continue;
     LinearLayout row=new LinearLayout(this);
     row.setGravity(Gravity.CENTER_VERTICAL);
     row.setPadding(dp(4),dp(6),dp(4),dp(6));
     if(index==emEdicao)row.setBackgroundColor(getColor(R.color.lavanda));
     if(gain || !item.optBoolean("recorrente",false)) row.setOnClickListener(v->editar(gain,index));

     LinearLayout textos=new LinearLayout(this);
     textos.setOrientation(1);
     TextView desc=new TextView(this);
     desc.setText(item.optString("descricao"));
     desc.setTextColor(getColor(R.color.texto));
     desc.setTextSize(12);
     textos.addView(desc);
     String info=Categorias.info(item);
     if(!info.isEmpty()){
       TextView sub=new TextView(this);
       sub.setText(info);
       sub.setTextColor(getColor(R.color.texto_suave));
       sub.setTextSize(10);
       textos.addView(sub);
     }
     if(!gain && item.optBoolean("recorrente",false)){
       TextView status=new TextView(this); boolean pago=item.optBoolean("pago",false);
       status.setText(pago?"✓ PAGO  ·  DESFAZER":"◷  PENDENTE  ·  MARCAR COMO PAGO");
       status.setTextSize(10); status.setTypeface(null,1);
       status.setTextColor(getColor(pago?R.color.verde:R.color.destaque));
       status.setGravity(Gravity.CENTER); status.setPadding(dp(10),dp(7),dp(10),dp(7));
       status.setBackgroundResource(R.drawable.bg_status_recorrencia);
       LinearLayout.LayoutParams statusLp=new LinearLayout.LayoutParams(-2,-2); statusLp.topMargin=dp(6);
       status.setMinHeight(dp(34)); status.setClickable(true); status.setFocusable(true);
       status.setOnClickListener(v->{
         try{item.put("pago",!item.optBoolean("pago",false));}catch(Exception ignored){}
         render(false); totals(); persistirStatusSeExistente();
       });
       textos.addView(status,statusLp);
     }
     row.addView(textos,new LinearLayout.LayoutParams(0,-2,1));

     TextView val=new TextView(this);
     val.setText(money(Dinheiro.centavos(item)));
     val.setTextColor(gain?getColor(R.color.verde):getColor(R.color.vermelho));
     val.setTextSize(12);row.addView(val);
     TextView remove=new TextView(this);
     remove.setText("  ×");
     remove.setTextSize(20);
     remove.setTextColor(getColor(R.color.destaque));
     remove.setPadding(dp(8),0,dp(4),0);
     remove.setOnClickListener(v->{
       if(!gain && item.optBoolean("recorrente",false)){
         try{item.put("excluida",true);}catch(Exception ignored){}
       }else{
         JSONArray filtered=new JSONArray();
         for(int k=0;k<data.length();k++) if(k!=index)filtered.put(data.opt(k));
         if(gain)ganhos=filtered; else gastos=filtered;
       }
       if((gain?editG:editD)>=0)cancelarEdicao(gain);
       render(gain);totals();});
     row.addView(remove);
     box.addView(row);
   }
 }

 private void totals(){
   long g=sum(ganhos),d=sum(gastos),pagos=Dinheiro.somaPagos(gastos);
   long pendentes=d-pagos,atual=g-pagos,previsto=g-d;
   totalG.setText(money(g));
   totalD.setText(money(pagos));
   resG.setText(money(g));
   resD.setText(money(pagos));
   // o que falta pagar e o saldo previsto só aparecem quando há despesa pendente
   rowPend.setVisibility(pendentes>0?View.VISIBLE:View.GONE);
   resPend.setText(money(pendentes));
   saldo.setText(money(atual));
   saldo.setTextColor(atual<0?getColor(R.color.vermelho):getColor(R.color.destaque));
   saldoPrev.setVisibility(pendentes>0?View.VISIBLE:View.GONE);
   saldoPrev.setText("Saldo previsto depois de pagar tudo: "+money(previsto));
   saldoPrev.setTextColor(previsto<0?getColor(R.color.vermelho):getColor(R.color.texto_suave));
   JSONArray gastosAtivos=new JSONArray(); for(int i=0;i<gastos.length();i++){JSONObject it=gastos.optJSONObject(i);if(it!=null&&!it.optBoolean("excluida",false))gastosAtivos.put(it);}
   pizza.setDados(Categorias.agrupar(gastosAtivos),Dinheiro.soma(gastosAtivos));
   // aviso da meta: usa o saldo PREVISTO (ganhos menos todos os gastos, inclusive os pendentes)
   long meta=0; try{if(!metaRef.getText().toString().trim().isEmpty())meta=Dinheiro.parse(metaRef.getText().toString());}catch(Exception ignored){}
   if(meta>0){
     int sit=Meta.situacao(previsto,meta);
     avisoMeta.setVisibility(View.VISIBLE);
     avisoMeta.setText(Meta.mensagem(previsto,meta,pendentes>0));
     avisoMeta.setTextColor(getColor(sit==Meta.ABAIXO?R.color.vermelho:sit==Meta.ATENCAO?R.color.aviso:R.color.verde));
   }
   else avisoMeta.setVisibility(View.GONE);
 }

 private void persistirStatusSeExistente(){
   if(!edit)return;
   try{
     JSONObject p=new JSONObject();
     p.put("id",id); p.put("criada",criada>0?criada:id);
     if(fixada){p.put("fixada",true);p.put("fixadaEm",fixadaEm);}
     p.put("nome",nome.getText().toString().trim());
     p.put("mesReferencia",mesRef.getSelectedItemPosition()+1);
     p.put("anoReferencia",Integer.parseInt(anoRef.getText().toString().trim()));
     p.put("metaCentavos",metaRef.getText().toString().trim().isEmpty()?0:Dinheiro.parse(metaRef.getText().toString()));
     p.put("ganhos",ganhos); p.put("gastos",gastos); p.put("updated",System.currentTimeMillis());
     PlanilhaStorage.salvar(this,p);
   }catch(Exception ignored){}
 }

 private void save(){
   String n=nome.getText().toString().trim();
   if(n.isEmpty()){
     nome.setError("Informe o nome da planilha");
     return;
   }
   try{
     JSONObject p=new JSONObject();
     p.put("id",id);
     p.put("criada",criada>0?criada:id);
     if(fixada){
       p.put("fixada",true);
       p.put("fixadaEm",fixadaEm);
     }
     p.put("nome",n);
     int ano=Integer.parseInt(anoRef.getText().toString().trim()); if(ano<2000||ano>2100)throw new Exception("Ano inválido");
     p.put("mesReferencia",mesRef.getSelectedItemPosition()+1); p.put("anoReferencia",ano);
     p.put("metaCentavos",metaRef.getText().toString().trim().isEmpty()?0:Dinheiro.parse(metaRef.getText().toString()));
     p.put("ganhos",ganhos);
     p.put("gastos",gastos);
     p.put("updated",System.currentTimeMillis());
     RecorrenciaStorage.aplicar(this,p);
     PlanilhaStorage.salvar(this,p);
     Toast.makeText(this,edit?"Planilha atualizada!":"Planilha salva!",Toast.LENGTH_SHORT).show();
     finish();
   }
   catch(Exception e){
     Toast.makeText(this,"Não foi possível salvar. Confira o ano e os valores.",Toast.LENGTH_SHORT).show();
   }
 }

 private EditText campoDialog(String dica){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(dica);e.setTextSize(13);e.setPadding(dp(12),dp(8),dp(12),dp(8));e.setBackgroundResource(R.drawable.bg_campo);return e;}
 private void dialogRecorrente(){
   LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(18),dp(8),dp(18),0);
   EditText desc=campoDialog("Nome da despesa");EditText valor=campoDialog("Valor mensal (R$)");valor.setInputType(8194);
   EditText mes=campoDialog("Mês inicial (1 a 12)");mes.setInputType(2);mes.setText(String.valueOf(mesRef.getSelectedItemPosition()+1));
   EditText ano=campoDialog("Ano inicial");ano.setInputType(2);ano.setText(anoRef.getText().toString());
   EditText qtd=campoDialog("Quantidade de meses");qtd.setInputType(2);
   Spinner categoria=new Spinner(this);categoria.setAdapter(Tema.adaptador(this,Categorias.GASTOS));
   for(View v:new View[]{desc,valor,categoria,mes,ano,qtd}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(46));lp.bottomMargin=dp(8);box.addView(v,lp);}
   valor.addTextChangedListener(new MascaraDinheiro(valor));
   new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Nova despesa recorrente").setView(box)
    .setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(d,w)->{
      try{String nomeDesp=desc.getText().toString().trim();long cent=Dinheiro.parse(valor.getText().toString());int m=Integer.parseInt(mes.getText().toString()),a=Integer.parseInt(ano.getText().toString()),n=Integer.parseInt(qtd.getText().toString());
       if(nomeDesp.isEmpty()||cent<=0||m<1||m>12||a<2000||a>2100||n<1||n>120)throw new Exception();
       JSONObject r=new JSONObject();r.put("id",System.currentTimeMillis());r.put("descricao",nomeDesp);r.put("centavos",cent);r.put("categoria",categoria.getSelectedItem().toString());r.put("mesInicio",m);r.put("anoInicio",a);r.put("quantidadeMeses",n);r.put("ativa",true);RecorrenciaStorage.salvar(this,r);
       JSONObject atual=new JSONObject();atual.put("id",id);atual.put("nome",nome.getText().toString().trim());atual.put("criada",criada>0?criada:id);atual.put("mesReferencia",mesRef.getSelectedItemPosition()+1);atual.put("anoReferencia",Integer.parseInt(anoRef.getText().toString()));atual.put("metaCentavos",metaRef.getText().toString().trim().isEmpty()?0:Dinheiro.parse(metaRef.getText().toString()));atual.put("ganhos",ganhos);atual.put("gastos",gastos);RecorrenciaStorage.aplicar(this,atual);gastos=atual.optJSONArray("gastos");if(gastos==null)gastos=new JSONArray();render(false);totals();Toast.makeText(this,"Despesa programada para os meses selecionados.",Toast.LENGTH_LONG).show();
      }catch(Exception ex){Toast.makeText(this,"Confira os dados da recorrência.",Toast.LENGTH_LONG).show();}
    }).show();
 }
 private void dialogEncerrarRecorrencia(){
   JSONArray a=RecorrenciaStorage.listar(this);
   java.util.ArrayList<JSONObject> ativas=new java.util.ArrayList<>();
   for(int i=0;i<a.length();i++){
     JSONObject r=a.optJSONObject(i);
     if(r!=null&&r.optBoolean("ativa",true))ativas.add(r);
   }
   if(ativas.isEmpty()){
     Toast.makeText(this,"Não há recorrências ativas.",Toast.LENGTH_SHORT).show();
     return;
   }
   LinearLayout lista=new LinearLayout(this);
   lista.setOrientation(LinearLayout.VERTICAL);
   lista.setPadding(dp(20),dp(8),dp(20),dp(4));
   final androidx.appcompat.app.AlertDialog dialog=new androidx.appcompat.app.AlertDialog.Builder(this)
       .setTitle("Encerrar recorrência")
       .setView(lista)
       .setNegativeButton("Cancelar",null)
       .create();
   for(JSONObject recorrencia:ativas){
     LinearLayout opcao=new LinearLayout(this);
     opcao.setGravity(Gravity.CENTER_VERTICAL);
     opcao.setPadding(dp(14),dp(12),dp(14),dp(12));
     opcao.setBackgroundResource(R.drawable.bg_opcao_recorrencia);
     TextView nomeOpcao=new TextView(this);
     nomeOpcao.setText(recorrencia.optString("descricao","Despesa recorrente"));
     nomeOpcao.setTextColor(getColor(R.color.texto));
     nomeOpcao.setTextSize(14); nomeOpcao.setTypeface(null,1);
     opcao.addView(nomeOpcao,new LinearLayout.LayoutParams(0,-2,1));
     TextView acao=new TextView(this);
     acao.setText("Encerrar  ›"); acao.setTextColor(getColor(R.color.destaque));
     acao.setTextSize(11); acao.setTypeface(null,1);
     opcao.addView(acao);
     LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
     lp.bottomMargin=dp(9); lista.addView(opcao,lp);
     opcao.setClickable(true); opcao.setFocusable(true);
     opcao.setOnClickListener(v->{
       long recorrenciaId=recorrencia.optLong("id");
       RecorrenciaStorage.encerrar(this,recorrenciaId);
       // Atualiza a planilha que ainda pode estar aberta no editor.
       JSONArray novos=new JSONArray();
       for(int i=0;i<gastos.length();i++){
         JSONObject item=gastos.optJSONObject(i);
         if(item==null)continue;
         boolean futura=false;
         if(item.optLong("recorrenciaId",-1)==recorrenciaId&&!item.optBoolean("pago",false)){
           int periodo=anoRef.getText().toString().trim().isEmpty()?0:Integer.parseInt(anoRef.getText().toString().trim())*12+(mesRef.getSelectedItemPosition()+1);
           Calendar hoje=Calendar.getInstance(); int periodoAtual=hoje.get(Calendar.YEAR)*12+hoje.get(Calendar.MONTH)+1;
           futura=periodo>periodoAtual;
         }
         if(!futura)novos.put(item);
       }
       gastos=novos; render(false); totals(); dialog.dismiss();
       Toast.makeText(this,"Recorrência encerrada. Os lançamentos anteriores foram mantidos.",Toast.LENGTH_LONG).show();
     });
   }
   dialog.show();
 }

 private long sum(JSONArray a){
   return Dinheiro.soma(a);
 }
 private String money(long centavos){
   return Dinheiro.formatar(centavos);
 }
 private int dp(int n){
   return (int)(n*getResources().getDisplayMetrics().density+.5f);
 }

}

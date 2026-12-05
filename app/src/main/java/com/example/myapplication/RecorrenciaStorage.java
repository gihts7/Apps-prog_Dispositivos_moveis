package com.example.myapplication;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Calendar;

/** Armazena modelos de despesas recorrentes e gera uma ocorrência por planilha/mês. */
public final class RecorrenciaStorage {
    private static final String PREF="organiza_din_dados", KEY="recorrencias";
    private RecorrenciaStorage(){}
    public static JSONArray listar(Context c){
        try{return new JSONArray(c.getSharedPreferences(PREF,0).getString(KEY,"[]"));}
        catch(Exception e){return new JSONArray();}
    }
    private static void gravar(Context c,JSONArray a){c.getSharedPreferences(PREF,0).edit().putString(KEY,a.toString()).apply();}
    public static void salvar(Context c,JSONObject r){
        JSONArray a=listar(c), out=new JSONArray(); boolean achou=false;
        for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i); if(x==null)continue;
            if(x.optLong("id")==r.optLong("id")){out.put(r);achou=true;}else out.put(x);}
        if(!achou)out.put(r);gravar(c,out);
    }
    public static void encerrar(Context c,long id){
        JSONArray modelos=listar(c);
        for(int i=0;i<modelos.length();i++){JSONObject x=modelos.optJSONObject(i);if(x!=null&&x.optLong("id")==id)try{x.put("ativa",false);}catch(Exception ignored){}}
        gravar(c,modelos);
        Calendar hoje=Calendar.getInstance();int mesAtual=hoje.get(Calendar.YEAR)*12+hoje.get(Calendar.MONTH)+1;
        JSONArray planilhas=PlanilhaStorage.listar(c);
        for(int i=0;i<planilhas.length();i++){
            JSONObject p=planilhas.optJSONObject(i);if(p==null)continue;
            int periodo=p.optInt("anoReferencia")*12+p.optInt("mesReferencia");
            if(periodo<=mesAtual)continue;
            JSONArray gastos=p.optJSONArray("gastos"), novos=new JSONArray();boolean mudou=false;
            if(gastos!=null)for(int j=0;j<gastos.length();j++){
                JSONObject item=gastos.optJSONObject(j);
                if(item!=null&&item.optLong("recorrenciaId",-1)==id&&!item.optBoolean("pago",false)){mudou=true;continue;}
                if(item!=null)novos.put(item);
            }
            if(mudou)try{p.put("gastos",novos);PlanilhaStorage.salvar(c,p);}catch(Exception ignored){}
        }
    }
    /** Coloca na planilha as despesas recorrentes do mês. Devolve true se algo foi adicionado. */
    public static boolean aplicar(Context c,JSONObject p){
        int mes=p.optInt("mesReferencia",0), ano=p.optInt("anoReferencia",0); if(mes<1||mes>12||ano<2000)return false;
        JSONArray gastos=p.optJSONArray("gastos");if(gastos==null)gastos=new JSONArray(); boolean mudou=false;
        JSONArray modelos=listar(c);
        for(int i=0;i<modelos.length();i++){
            JSONObject r=modelos.optJSONObject(i);if(r==null||!r.optBoolean("ativa",true))continue;
            int inicio=r.optInt("anoInicio")*12+r.optInt("mesInicio"); int atual=ano*12+mes; int desloc=atual-inicio;
            if(desloc<0||desloc>=r.optInt("quantidadeMeses",0))continue;
            long rid=r.optLong("id"); boolean existe=false;
            for(int j=0;j<gastos.length();j++){JSONObject item=gastos.optJSONObject(j);if(item!=null&&item.optLong("recorrenciaId",-1)==rid){existe=true;break;}}
            if(existe)continue;
            try{JSONObject item=new JSONObject();item.put("descricao",r.optString("descricao"));item.put("centavos",r.optLong("centavos"));item.put("categoria",r.optString("categoria","Outros"));item.put("data",inicioDoMes(ano,mes));item.put("pago",false);item.put("recorrente",true);item.put("recorrenciaId",rid);gastos.put(item);mudou=true;}catch(JSONException ignored){}
        }
        if(mudou)try{p.put("gastos",gastos);}catch(Exception ignored){}
        return mudou;
    }
    public static void aplicarTodas(Context c){JSONArray a=PlanilhaStorage.listar(c);for(int i=0;i<a.length();i++){JSONObject p=a.optJSONObject(i);if(p!=null&&aplicar(c,p))PlanilhaStorage.salvar(c,p);}}
    private static long inicioDoMes(int ano,int mes){Calendar c=Calendar.getInstance();c.clear();c.set(ano,mes-1,1,12,0,0);return c.getTimeInMillis();}
}

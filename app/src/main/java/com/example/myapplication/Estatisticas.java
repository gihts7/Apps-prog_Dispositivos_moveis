package com.example.myapplication;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Números da tela de resumo, calculados a partir de todas as planilhas. */
public final class Estatisticas {

    /** Ganhos e gastos de um mês (somando as planilhas daquele mês). */
    public static class Mes {
        public final int ano, mes;
        public final long ganhos, gastos;

        Mes(int ano, int mes, long ganhos, long gastos) {
            this.ano = ano;
            this.mes = mes;
            this.ganhos = ganhos;
            this.gastos = gastos;
        }

        public String rotulo() {
            return String.format("%02d/%02d", mes, ano % 100);
        }
    }

    public static final int MAX_MESES = 6;

    public final int planilhas;
    public final long ganhos, pagos, pendentes;
    public final long maiorGasto, maiorGanho;
    public final String maiorGastoDescricao, maiorGastoPlanilha, maiorGanhoDescricao, maiorGanhoPlanilha;
    /** Todos os gastos ativos (pagos e a pagar), de todas as planilhas, para o gráfico por categoria. */
    public final JSONArray gastosAtivos;
    /** Últimos meses com planilha, do mais antigo para o mais novo. */
    public final List<Mes> meses;

    private Estatisticas(int planilhas, long ganhos, long pagos, long pendentes,
                         long maiorGasto, String mgDesc, String mgPlan,
                         long maiorGanho, String maDesc, String maPlan,
                         JSONArray gastosAtivos, List<Mes> meses) {
        this.planilhas = planilhas;
        this.ganhos = ganhos;
        this.pagos = pagos;
        this.pendentes = pendentes;
        this.maiorGasto = maiorGasto;
        this.maiorGastoDescricao = mgDesc;
        this.maiorGastoPlanilha = mgPlan;
        this.maiorGanho = maiorGanho;
        this.maiorGanhoDescricao = maDesc;
        this.maiorGanhoPlanilha = maPlan;
        this.gastosAtivos = gastosAtivos;
        this.meses = meses;
    }

    public static Estatisticas de(JSONArray todas) {
        int n = 0;
        long g = 0, pg = 0, pe = 0, maiorGasto = 0, maiorGanho = 0;
        String mgDesc = "", mgPlan = "", maDesc = "", maPlan = "";
        JSONArray ativos = new JSONArray();
        TreeMap<Integer, long[]> porMes = new TreeMap<>(); // ano*12+(mes-1) -> {ganhos, gastos}

        for (int i = 0; i < todas.length(); i++) {
            JSONObject p = todas.optJSONObject(i);
            if (p == null) continue;
            n++;
            String nome = p.optString("nome", "Minha planilha");
            JSONArray ganhosArr = p.optJSONArray("ganhos"), gastosArr = p.optJSONArray("gastos");

            g += Dinheiro.soma(ganhosArr);
            pg += Dinheiro.somaPagos(gastosArr);
            pe += Dinheiro.somaPendentes(gastosArr);

            if (ganhosArr != null) for (int k = 0; k < ganhosArr.length(); k++) {
                JSONObject it = ganhosArr.optJSONObject(k);
                if (it == null || it.optBoolean("excluida", false)) continue;
                long v = Dinheiro.centavos(it);
                if (v > maiorGanho) {
                    maiorGanho = v;
                    maDesc = it.optString("descricao");
                    maPlan = nome;
                }
            }
            if (gastosArr != null) for (int k = 0; k < gastosArr.length(); k++) {
                JSONObject it = gastosArr.optJSONObject(k);
                if (it == null || it.optBoolean("excluida", false)) continue;
                ativos.put(it);
                long v = Dinheiro.centavos(it);
                if (v > maiorGasto) {
                    maiorGasto = v;
                    mgDesc = it.optString("descricao");
                    mgPlan = nome;
                }
            }

            int mes = p.optInt("mesReferencia", 0), ano = p.optInt("anoReferencia", 0);
            if (mes >= 1 && mes <= 12 && ano >= 2000) {
                long[] acc = porMes.get(ano * 12 + mes - 1);
                if (acc == null) {
                    acc = new long[2];
                    porMes.put(ano * 12 + mes - 1, acc);
                }
                acc[0] += Dinheiro.soma(ganhosArr);
                acc[1] += Dinheiro.soma(gastosArr);
            }
        }

        List<Mes> todosMeses = new ArrayList<>();
        for (Map.Entry<Integer, long[]> e : porMes.entrySet()) {
            todosMeses.add(new Mes(e.getKey() / 12, e.getKey() % 12 + 1, e.getValue()[0], e.getValue()[1]));
        }
        List<Mes> ultimos = todosMeses.subList(Math.max(0, todosMeses.size() - MAX_MESES), todosMeses.size());

        return new Estatisticas(n, g, pg, pe, maiorGasto, mgDesc, mgPlan, maiorGanho, maDesc, maPlan,
                ativos, new ArrayList<>(ultimos));
    }

    public long totalGastos() {
        return pagos + pendentes;
    }

    public long saldoAtual() {
        return ganhos - pagos;
    }

    public long previsto() {
        return ganhos - pagos - pendentes;
    }

    public long mediaGastosPorPlanilha() {
        return planilhas == 0 ? 0 : totalGastos() / planilhas;
    }

    /** Quanto dos ganhos sobra (em %), contando tudo que falta pagar. Null se não há ganhos. */
    public Integer sobraPercentual() {
        if (ganhos <= 0) return null;
        return (int) Math.round((ganhos - totalGastos()) * 100.0 / ganhos);
    }
}

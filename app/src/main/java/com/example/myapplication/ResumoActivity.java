package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import android.view.ViewGroup;

import org.json.JSONArray;

/** Resumo geral (todas as planilhas) e estatísticas. */
public class ResumoActivity extends AppCompatActivity {

    private TextView saldo, ganhos, pagos, pendentes, previsto, qtd;
    private View rowPendentes, rowPrevisto;
    private TextView sobra, sobraSub, media, maiorGasto, maiorGastoSub, maiorGanho, maiorGanhoSub;
    private PizzaView pizza;
    private BarrasView barras;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.resumo_geral);
        VisualHelper.aplicarBarrasSistema(findViewById(R.id.rootResumo));
        VisualHelper.instalarToque(findViewById(R.id.rootResumo));

        saldo = findViewById(R.id.txtRSaldo);
        ganhos = findViewById(R.id.txtRGanhos);
        pagos = findViewById(R.id.txtRPagos);
        pendentes = findViewById(R.id.txtRPendentes);
        previsto = findViewById(R.id.txtRPrevisto);
        qtd = findViewById(R.id.txtRQtd);
        rowPendentes = findViewById(R.id.rowRPendentes);
        rowPrevisto = findViewById(R.id.rowRPrevisto);
        sobra = findViewById(R.id.txtESobra);
        sobraSub = findViewById(R.id.txtESobraSub);
        media = findViewById(R.id.txtEMedia);
        maiorGasto = findViewById(R.id.txtEMaiorGasto);
        maiorGastoSub = findViewById(R.id.txtEMaiorGastoSub);
        maiorGanho = findViewById(R.id.txtEMaiorGanho);
        maiorGanhoSub = findViewById(R.id.txtEMaiorGanhoSub);
        pizza = findViewById(R.id.pizzaResumo);
        barras = findViewById(R.id.barrasResumo);

        findViewById(R.id.btnVoltarResumo).setOnClickListener(v -> finish());
        ViewGroup conteudo = findViewById(R.id.conteudoResumo);
        if (conteudo != null) VisualHelper.animarFilhos(conteudo);
    }

    @Override
    protected void onResume() {
        super.onResume();
        RecorrenciaStorage.aplicarTodas(this); // para os números baterem com os da lista
        atualizar();
    }

    private void atualizar() {
        JSONArray todas = PlanilhaStorage.listar(this);
        Estatisticas e = Estatisticas.de(todas);

        // ---- resumo geral
        saldo.setText(Dinheiro.formatar(e.saldoAtual()));
        saldo.setScaleX(0.98f); saldo.setScaleY(0.98f);
        saldo.animate().scaleX(1f).scaleY(1f).setDuration(220).start();
        saldo.setTextColor(getColor(e.saldoAtual() < 0 ? R.color.vermelho : R.color.destaque));
        ganhos.setText(Dinheiro.formatar(e.ganhos));
        pagos.setText(Dinheiro.formatar(e.pagos));
        rowPendentes.setVisibility(e.pendentes > 0 ? View.VISIBLE : View.GONE);
        pendentes.setText(Dinheiro.formatar(e.pendentes));
        rowPrevisto.setVisibility(e.pendentes > 0 ? View.VISIBLE : View.GONE);
        previsto.setText(Dinheiro.formatar(e.previsto()));
        previsto.setTextColor(getColor(e.previsto() < 0 ? R.color.vermelho : R.color.texto));
        qtd.setText(e.planilhas == 0 ? "Nenhuma planilha ainda"
                : e.planilhas == 1 ? "1 planilha" : e.planilhas + " planilhas");

        // ---- estatísticas
        Integer s = e.sobraPercentual();
        sobra.setText(s == null ? "—" : s + "%");
        sobra.setTextColor(getColor(s != null && s < 0 ? R.color.vermelho : R.color.texto));
        sobraSub.setText(s == null ? "Sem ganhos lançados" : "dos ganhos sobra, contando o que falta pagar");

        media.setText(e.planilhas == 0 ? "—" : Dinheiro.formatar(e.mediaGastosPorPlanilha()));

        maiorGasto.setText(e.maiorGasto > 0 ? Dinheiro.formatar(e.maiorGasto) : "—");
        maiorGastoSub.setText(e.maiorGasto > 0 ? e.maiorGastoDescricao + "  •  " + e.maiorGastoPlanilha : "Nenhum gasto ainda");
        maiorGanho.setText(e.maiorGanho > 0 ? Dinheiro.formatar(e.maiorGanho) : "—");
        maiorGanhoSub.setText(e.maiorGanho > 0 ? e.maiorGanhoDescricao + "  •  " + e.maiorGanhoPlanilha : "Nenhum ganho ainda");

        // ---- gráficos
        pizza.setDados(Categorias.agrupar(e.gastosAtivos), Dinheiro.soma(e.gastosAtivos));
        barras.setDados(e.meses);
    }
}

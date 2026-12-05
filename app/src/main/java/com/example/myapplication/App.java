package com.example.myapplication;

import android.app.Application;

/** Aplica o tema escolhido (claro, escuro ou do sistema) assim que o app abre. */
public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Tema.aplicar(this);
    }
}

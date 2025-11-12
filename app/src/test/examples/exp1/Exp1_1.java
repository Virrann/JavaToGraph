package org;

import org.Exp1_2;  // importa a outra classe

public class Exp1_1 {

    public void metodo1() {
        System.out.println("Método 1 da Exp1_1");
        Exp1_2 e2 = new Exp1_2();
        e2.metodo2();
    }

    public void metodo2(){

        System.out.println("Método 2 da Exp1_1");
        Exp1_2 e2 = new Exp1_2();
        System.out.println(e2.a);

    }

    public static void main(String[] args) {
        Exp1_1 e1 = new Exp1_1();
        e1.metodo1();
    }
}

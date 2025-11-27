package br.com.lanhouse.model;

public class Computador {
    private int id;
    private int numero;
    private String status; // "Livre" ou "Ocupado"

    public Computador() {}
    public Computador(int id,int numero,String status){this.id=id;this.numero=numero;this.status=status;}
    public Computador(int numero,String status){this(0,numero,status);}
    // getters/setters
    public int getId(){return id;}
    public void setId(int id){this.id=id;}
    public int getNumero(){return numero;}
    public void setNumero(int numero){this.numero=numero;}
    public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;}

    @Override
public String toString() {
    // Mostra o número do computador
    return String.valueOf(numero);
}

}

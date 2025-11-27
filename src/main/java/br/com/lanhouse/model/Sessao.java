package br.com.lanhouse.model;

public class Sessao {
    private int id;
    private int idCliente;
    private int idComputador;
    private String inicio;
    private String fim;

    public Sessao(){}
    public Sessao(int id,int idCliente,int idComputador,String inicio,String fim){
        this.id=id;this.idCliente=idCliente;this.idComputador=idComputador;this.inicio=inicio;this.fim=fim;
    }
    // getters/setters
    public int getId(){return id;}
    public void setId(int id){this.id=id;}
    public int getIdCliente(){return idCliente;}
    public void setIdCliente(int idCliente){this.idCliente=idCliente;}
    public int getIdComputador(){return idComputador;}
    public void setIdComputador(int idComputador){this.idComputador=idComputador;}
    public String getInicio(){return inicio;}
    public void setInicio(String inicio){this.inicio=inicio;}
    public String getFim(){return fim;}
    public void setFim(String fim){this.fim=fim;}
    public int getTempoRestante() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTempoRestante'");
    }
}

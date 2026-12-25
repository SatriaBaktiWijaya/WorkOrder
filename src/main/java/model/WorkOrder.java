package model;

public class WorkOrder {

    private String id;
    private String pelanggan;
    private String barang;
    private String status;
    private double biaya;

    public WorkOrder() {
    }

    public WorkOrder(String id, String pelanggan, String barang, String status, double biaya) {
        this.id = id;
        this.pelanggan = pelanggan;
        this.barang = barang;
        this.status = status;
        this.biaya = biaya;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(String pelanggan) {
        this.pelanggan = pelanggan;
    }

    public String getBarang() {
        return barang;
    }

    public void setBarang(String barang) {
        this.barang = barang;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getBiaya() {
        return biaya;
    }

    public void setBiaya(double biaya) {
        this.biaya = biaya;
    }
}

public class CameraKit extends Equipment {
    private int lensCount;
    private boolean hasTripod;

    public CameraKit(String id, String name, double baseDailyPrice, int lensCount, boolean hasTripod) {
        super(id, name, baseDailyPrice);
        this.lensCount = lensCount;
        this.hasTripod = hasTripod;
    }

    public int getLensCount() { return lensCount; }
    public boolean isHasTripod() { return hasTripod; }

    @Override
    public double calculateDailyPrice() {
        double price = getBaseDailyPrice();
        price += lensCount * 10;
        if (hasTripod) price += 15;
        return price;
    }

    @Override
    public String getDetails() {
        return "Obiektywy: " + lensCount + (hasTripod ? ", Statyw" : ", Bez statywu");
    }
}

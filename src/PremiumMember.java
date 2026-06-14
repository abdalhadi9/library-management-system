public class PremiumMember extends Member {
    public PremiumMember(String name, int memberId) {
        super(name, memberId);
    }

    @Override
    public int getMaxBooks() {
        return 5; }

    @Override
    public String getLimitMessage() {
        return "Premium member limit reached (5 books).";
    }
}
public class StudentMember extends Member {
    public StudentMember(String name, int memberId) {
        super(name, memberId);
    }

    @Override
    public int getMaxBooks() {
        return 3; }

    @Override
    public String getLimitMessage() {
        return "Student member limit reached (3 books).";
    }
}
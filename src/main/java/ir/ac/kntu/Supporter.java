package ir.ac.kntu;

public class Supporter extends User{
    private String name;
    private String username;

    public Supporter(int id, String name, String username, String password) {
        super(id, password);
        
        this.name = name;
        this.username = username;
    }
    
}

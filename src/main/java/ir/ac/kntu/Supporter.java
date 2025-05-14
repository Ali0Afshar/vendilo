package ir.ac.kntu;

public class Supporter extends User{
    private String name;
    private String username;

    public Supporter(String name, String username, String password) {
        super(password);
        
        this.name = name;
        this.username = username;
    }
    
}

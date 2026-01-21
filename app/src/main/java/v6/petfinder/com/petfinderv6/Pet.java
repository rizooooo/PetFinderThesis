package v6.petfinder.com.petfinderv6;

/**
 * Created by Darrell Carl on 22/01/2017.
 */

public class Pet {
    private int id;
    private String petLog;
    private String address;


    public Pet(int petID, String logPet, String addr){
        id = petID;
        petLog = logPet;
        address = addr;
    }

    public String getPetLog() {
        return petLog;
    }

    public int getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }
}

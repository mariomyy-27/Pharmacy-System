package sample.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class UserService {
    private final String filePath =
            "Week3/Data/users.txt";

    public boolean isAuthorized(String userName, String password) {
        try (
                BufferedReader reader = new BufferedReader(
                        new FileReader(filePath)
                )
        ) {
            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split(",");

                String savedUserName = parts[0].trim();
                String savedPassword = parts[1];

                if (savedUserName.equalsIgnoreCase(userName.trim())
                        && savedPassword.equals(password)) {
                    return true;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean userNameExists(String userName) {
        try (
                BufferedReader reader = new BufferedReader(
                        new FileReader(filePath)
                )
        ) {
            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split(",");

                if (parts[0].trim().equalsIgnoreCase(userName.trim())) {
                    return true;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean registerNewUser(String userName, String password){

        userName = userName.toLowerCase();
        if (userNameExists(userName)){
            return false;
        }

        try(
                BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))
        ){
            writer.write(userName + "," + password);
            writer.newLine();

            return true;
        }catch (IOException e){
            e.printStackTrace();
        }

        return false;

    }

    public boolean changePassword(String userName, String oldPassword, String newPassword) {

    List<String> users = new ArrayList<>();
    boolean passwordChanged = false;

    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

        String line;

        while ((line = reader.readLine()) != null) {

            String[] parts = line.split(",", 2);

            if (parts.length == 2 &&
                    parts[0].trim().equalsIgnoreCase(userName.trim()) &&
                    parts[1].equals(oldPassword)) {

                users.add(parts[0] + "," + newPassword);
                passwordChanged = true;

            } else {
                users.add(line);
            }
        }

    } catch (IOException e) {
        e.printStackTrace();
        return false;
    }

    if (!passwordChanged) {
        return false;
    }

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {

        for (String user : users) {
            writer.write(user);
            writer.newLine();
        }

        return true;

    } catch (IOException e) {
        e.printStackTrace();
        return false;
    }
}

    


}

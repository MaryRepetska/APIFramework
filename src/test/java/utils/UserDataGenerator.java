package utils;

import requestDTO.ReqUserDTO;

public class UserDataGenerator {

    public static ReqUserDTO generateRandomUser() {
        int id = (int) (System.currentTimeMillis() / 1000);
        String username = "user_" + id;
        return new ReqUserDTO(
                id,
                username,
                "Test",
                "User",
                username + "@gmail.com",
                "password123",
                "+380991112233",
                1
        );

    }
}

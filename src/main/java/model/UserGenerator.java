package model;

import java.util.Random;

public class UserGenerator {

    private static final Random random = new Random();

    public static User getRandomUser() {
        int randomNumber = random.nextInt(1000000);
        return new User(
                "test_user_" + randomNumber + "@yandex.ru",
                "Password" + randomNumber,
                "Name" + randomNumber
        );
    }

    public static User getUserWithoutEmail() {
        int randomNumber = random.nextInt(1000000);
        return new User(
                null,
                "Password" + randomNumber,
                "Name" + randomNumber
        );
    }
}
package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.UserService;
import ru.yandex.practicum.filmorate.storage.user.InMemoryUserStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.List;

class UserControllerTest {
    UserController userController;

    @BeforeEach
    public void setup() {
        UserStorage userStorage = new InMemoryUserStorage();
        UserService userService = new UserService(userStorage);
        userController = new UserController(userService);
    }

    private User createValidUser() {
        User user = new User();
        user.setEmail("mail@mail.ru");
        user.setLogin("login");
        user.setName("Name");
        user.setBirthday(LocalDate.of(1990, 1, 1));
        return user;
    }

    private User createUser() {
        return userController.create(createValidUser());
    }

    @Test
    public void getAllUsersFor0() {
        int expectedAmountOfUsers = 0;
        int actualAmountOfUsers = userController.findAll().size();
        Assertions.assertEquals(expectedAmountOfUsers, actualAmountOfUsers);
    }

    @Test
    public void getAllUsers() {
        createUser();
        createUser();

        int expectedAmountOfUsers = 2;
        int actualAmountOfUsers = userController.findAll().size();
        Assertions.assertEquals(expectedAmountOfUsers, actualAmountOfUsers);
    }

    @Test
    public void getNextId() {
        User user1 = createUser();
        User user2 = createUser();

        Long expectedId1 = 1L;
        Long expectedId2 = 2L;

        Assertions.assertEquals(expectedId1, user1.getId());
        Assertions.assertEquals(expectedId2, user2.getId());
    }

    @Test
    public void createUserWithNameKeepsName() {
        User created = createUser();

        Assertions.assertEquals("Name", created.getName());
    }

    @Test
    public void createUserWithBlankNameUsesLogin() {
        String[] blankNames = {null, "", " "};

        for (String name : blankNames) {
            User user = createValidUser();
            user.setName(name);

            User created = userController.create(user);

            Assertions.assertEquals("login", created.getName());
        }
    }

    @Test
    public void updateChangesAllFields() {
        User saved = createUser();

        User update = new User();
        update.setId(saved.getId());
        update.setEmail("new@yandex.ru");
        update.setLogin("newLogin");
        update.setName("New Name");
        update.setBirthday(LocalDate.of(1976, 9, 20));

        User updated = userController.update(update);

        Assertions.assertEquals(saved.getId(), updated.getId());
        Assertions.assertEquals("new@yandex.ru", updated.getEmail());
        Assertions.assertEquals("newLogin", updated.getLogin());
        Assertions.assertEquals("New Name", updated.getName());
        Assertions.assertEquals(LocalDate.of(1976, 9, 20), updated.getBirthday());
        Assertions.assertEquals(1, userController.findAll().size());
    }

    @Test
    public void updateUserWithBlankNameUsesNewLogin() {
        User saved = createUser();

        User update = createValidUser();
        update.setId(saved.getId());
        update.setLogin("newLogin");
        update.setName("");

        User updated = userController.update(update);

        Assertions.assertEquals("newLogin", updated.getName());
    }

    @Test
    public void updateUnknownUserThrowsNotFound() {
        createUser();

        User update = createValidUser();
        update.setId(999L);

        Assertions.assertThrows(NotFoundException.class, () -> userController.update(update));
    }

    @Test
    public void updateEmptyUserIsRejected() {
        ConditionsNotMetException exception = Assertions.assertThrows(ConditionsNotMetException.class,
                () -> userController.update(new User()));

        Assertions.assertEquals("Id должен быть указан", exception.getMessage());
    }

    @Test
    public void friendsListIsEmptyInitially() {
        User user = createUser();

        Assertions.assertTrue(userController.findFriends(user.getId()).isEmpty());
    }

    @Test
    public void addFriendIsMutual() {
        User user1 = createUser();
        User user2 = createUser();

        userController.addFriend(user1.getId(), user2.getId());

        List<User> friends1 = userController.findFriends(user1.getId());
        List<User> friends2 = userController.findFriends(user2.getId());
        Assertions.assertEquals(1, friends1.size());
        Assertions.assertEquals(user2.getId(), friends1.getFirst().getId());
        Assertions.assertEquals(1, friends2.size());
        Assertions.assertEquals(user1.getId(), friends2.getFirst().getId());
    }

    @Test
    public void addSameFriendTwiceDoesNotDuplicate() {
        User user1 = createUser();
        User user2 = createUser();

        userController.addFriend(user1.getId(), user2.getId());
        userController.addFriend(user1.getId(), user2.getId());
        userController.addFriend(user2.getId(), user1.getId());

        Assertions.assertEquals(1, userController.findFriends(user1.getId()).size());
        Assertions.assertEquals(1, userController.findFriends(user2.getId()).size());
    }

    @Test
    public void addSelfAsFriendIsRejected() {
        User user = createUser();

        ConditionsNotMetException exception = Assertions.assertThrows(ConditionsNotMetException.class,
                () -> userController.addFriend(user.getId(), user.getId()));

        Assertions.assertEquals("Нельзя добавить самого себя в друзья", exception.getMessage());
        Assertions.assertTrue(userController.findFriends(user.getId()).isEmpty());
    }

    @Test
    public void addFriendWithUnknownIdThrowsNotFound() {
        User user = createUser();

        Assertions.assertThrows(NotFoundException.class,
                () -> userController.addFriend(user.getId(), 999L));
        Assertions.assertThrows(NotFoundException.class,
                () -> userController.addFriend(999L, user.getId()));
        Assertions.assertTrue(userController.findFriends(user.getId()).isEmpty(),
                "Неудачная операция не должна менять список друзей");
    }

    @Test
    public void deleteFriendRemovesFromBothUsers() {
        User user1 = createUser();
        User user2 = createUser();
        userController.addFriend(user1.getId(), user2.getId());

        userController.deleteFriend(user1.getId(), user2.getId());

        Assertions.assertTrue(userController.findFriends(user1.getId()).isEmpty());
        Assertions.assertTrue(userController.findFriends(user2.getId()).isEmpty());
    }

    @Test
    public void deleteNotFriendDoesNothing() {
        User user1 = createUser();
        User user2 = createUser();

        Assertions.assertDoesNotThrow(() -> userController.deleteFriend(user1.getId(), user2.getId()));
        Assertions.assertTrue(userController.findFriends(user1.getId()).isEmpty());
    }

    @Test
    public void deleteFriendWithUnknownIdThrowsNotFound() {
        User user = createUser();

        Assertions.assertThrows(NotFoundException.class,
                () -> userController.deleteFriend(user.getId(), 999L));
        Assertions.assertThrows(NotFoundException.class,
                () -> userController.deleteFriend(999L, user.getId()));
    }

    @Test
    public void findFriendsOfUnknownUserThrowsNotFound() {
        Assertions.assertThrows(NotFoundException.class, () -> userController.findFriends(999L));
    }

    @Test
    public void commonFriendsReturnsOnlySharedFriends() {
        User user1 = createUser();
        User user2 = createUser();
        User common = createUser();
        User onlyUser1Friend = createUser();

        userController.addFriend(user1.getId(), user2.getId());
        userController.addFriend(user1.getId(), common.getId());
        userController.addFriend(user2.getId(), common.getId());
        userController.addFriend(user1.getId(), onlyUser1Friend.getId());

        List<User> commonFriends = userController.findCommonFriends(user1.getId(), user2.getId());

        Assertions.assertEquals(1, commonFriends.size());
        Assertions.assertEquals(common.getId(), commonFriends.getFirst().getId());
    }

    @Test
    public void commonFriendsIsEmptyWhenNoShared() {
        User user1 = createUser();
        User user2 = createUser();
        User user3 = createUser();
        userController.addFriend(user1.getId(), user3.getId());

        Assertions.assertTrue(userController.findCommonFriends(user1.getId(), user2.getId()).isEmpty());
    }

    @Test
    public void commonFriendsWithUnknownUserThrowsNotFound() {
        User user = createUser();

        Assertions.assertThrows(NotFoundException.class,
                () -> userController.findCommonFriends(user.getId(), 999L));
    }
}
package com.example.meowtivation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.example.meowtivation.classes.Pet;
import com.example.meowtivation.classes.PetState;
import com.example.meowtivation.classes.User;

public class PetUserTest {

    private User user;
    private Pet pet;

    @BeforeEach
    void setUp() {
        pet = new Pet("Buddy");
        user = new User("test@email.com", "password123", 01);
        user.setPet(pet);
    }

    // ==================== PET TESTS ====================

    @Test
    void testPetInitialization() {
        assertEquals("Buddy", pet.getName());
        assertEquals(1, pet.getLevel());
        assertEquals(0, pet.getXp());
        assertEquals(PetState.Normal, pet.getState());
    }

    @Test
    void testGainXP() {
        pet.gainXP(30);
        assertEquals(30, pet.getXp());
    }

    @Test
    void testLevelUp() {
        pet.gainXP(100);
        assertEquals(2, pet.getLevel());
        assertEquals(0, pet.getXp());
    }

    @Test
    void testNoLevelUpBelowThreshold() {
        pet.gainXP(99);
        assertEquals(1, pet.getLevel());
        assertEquals(99, pet.getXp());
    }

    @Test
    void testStateHappy() {
        pet.gainXP(80);
        assertEquals(PetState.Happy, pet.getState());
    }

    @Test
    void testStateNormal() {
        pet.gainXP(55);
        assertEquals(PetState.Normal, pet.getState());
    }

    @Test
    void testStateTired() {
        pet.gainXP(25);
        assertEquals(PetState.Tired, pet.getState());
    }

    @Test
    void testStateStressed() {
        pet.updateState();
        assertEquals(PetState.Stressed, pet.getState());
    }

    @Test
    void testGetStatus() {
        String status = pet.getStatus();
        assertTrue(status.contains("Buddy"));
        assertTrue(status.contains("Level: 1"));
        assertTrue(status.contains("XP: 0"));
    }

    @Test
    void testSetState() {
        pet.setState(PetState.Stressed);
        assertEquals(PetState.Stressed, pet.getState());
    }

    @Test
    void testSetName() {
        pet.setName("Max");
        assertEquals("Max", pet.getName());
    }

    @Test
    void testMultipleXPGains() {
        pet.gainXP(20);
        pet.gainXP(30);
        pet.gainXP(10);
        assertEquals(60, pet.getXp());
    }

    // ==================== USER TESTS ====================

    @Test
    void testUserInitialization() {
        assertEquals("test@email.com", user.getEmail());
        assertEquals(01, user.getUserId());
        assertNotNull(user.getPet());
    }

    @Test
    void testUserPetAssociation() {
        assertEquals(pet, user.getPet());
        assertEquals("Buddy", user.getPet().getName());
    }

    @Test
    void testResetPassword() {
        assertDoesNotThrow(() -> user.resetPassword("newPassword456"));
    }

    @Test
    void testAddUser() {
        User newUser = User.addUser("new@email.com", "pass123", 02);
        assertNotNull(newUser);
        assertEquals("new@email.com", newUser.getEmail());
        assertEquals(02, newUser.getUserId());
    }

    @Test
    void testSetEmail() {
        user.setEmail("updated@email.com");
        assertEquals("updated@email.com", user.getEmail());
    }

    @Test
    void testReplacePet() {
        Pet newPet = new Pet("Luna");
        user.setPet(newPet);
        assertEquals("Luna", user.getPet().getName());
    }

    @Test
    void testUserPetGainsXP() {
        user.getPet().gainXP(50);
        assertEquals(50, user.getPet().getXp());
        assertEquals(PetState.Normal, user.getPet().getState());
    }

    @Test
    void testUserWithNoPet() {
        User userNoPet = new User("nopet@email.com", "pass", 03);
        assertNull(userNoPet.getPet());
    }

    @Test
    void testRemoveUser() {
        assertDoesNotThrow(() -> user.removeUser());
    }

    @Test
    void testMultipleUsersWithPets() {
        Pet pet2 = new Pet("Charlie");
        User user2 = User.addUser("user2@email.com", "pass2", 04);
        user2.setPet(pet2);

        user.getPet().gainXP(80);
        user2.getPet().gainXP(10);

        assertEquals(PetState.Happy, user.getPet().getState());
        assertEquals(PetState.Stressed, user2.getPet().getState());
    }
}
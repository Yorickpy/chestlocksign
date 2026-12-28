package fr.yorick.localservermod;

import java.util.Map;

public interface SignData {
    Map<String, String> chestLock$getUsers();
    void chestLock$setUsers(Map<String, String> users);
}

package atm;

import java.io.*;
import java.util.*;

public class Repository<T extends Serializable> {
    private final Map<String, T> map = new HashMap<>();
    private final String fileName;

    public Repository(String fileName) {
        this.fileName = fileName;
    }

    // key assumed to be account number (use reflection or interface in bigger projects)
    public void save(T obj) {
        try {
            String key = extractKey(obj);
            map.put(key, obj);
        } catch (Exception e) {
            throw new RuntimeException("Saving failed: " + e.getMessage(), e);
        }
    }

    public T find(String key) {
        return map.get(key);
    }

    public Collection<T> findAll() {
        return map.values();
    }

    public void delete(String key) {
        map.remove(key);
    }

    public void persistAll() {
        List<T> list = new ArrayList<>(map.values());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(list);
        } catch (IOException e) {
            throw new RuntimeException("Persist failed: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> loadAll() {
        File f = new File(fileName);
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            Object obj = ois.readObject();
            return (List<T>) obj;
        } catch (Exception e) {
            System.out.println("Load failed: " + e.getMessage());
            return null;
        }
    }

    // very small utility: assumes T is BankAccount
    private String extractKey(T obj) throws Exception {
        if (obj instanceof BankAccount) return ((BankAccount) obj).getAccountNumber();
        throw new Exception("Unsupported key extraction");
    }
}

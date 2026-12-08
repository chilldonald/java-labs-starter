package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class RepositoryTest {

    @Test
    void savesAndFindsSampleById() {
        Repository<String, Sample> repo = new Repository<>();
        Sample s = new Sample("S-1", "cat", "cam", 16, SampleStatus.READY);
        repo.save("S-1", s);

        assertSame(s, repo.findById("S-1"));
        assertTrue(repo.contains("S-1"));
        assertNull(repo.findById("S-2"));
    }

    @Test
    void worksWithOtherTypes() {
        Repository<Integer, String> repo = new Repository<>();
        repo.save(1, "one");

        assertEquals("one", repo.findById(1));
    }

    @Test
    void saveWithSameIdReplacesValueAndKeepsSize() {
        Repository<Integer, String> repo = new Repository<>();
        repo.save(1, "old");
        repo.save(1, "new");

        assertEquals(1, repo.size());
        assertEquals("new", repo.findById(1));
    }

    @Test
    void findAllKeepsInsertionOrder() {
        Repository<Integer, String> repo = new Repository<>();
        repo.save(3, "c");
        repo.save(1, "a");
        repo.save(2, "b");

        assertEquals(Arrays.asList("c", "a", "b"), repo.findAll());
    }

    @Test
    void replacingValueKeepsOriginalPosition() {
        Repository<Integer, String> repo = new Repository<>();
        repo.save(1, "a");
        repo.save(2, "b");
        repo.save(1, "A");

        assertEquals(Arrays.asList("A", "b"), repo.findAll());
    }

    @Test
    void findAllReturnsCopy() {
        Repository<Integer, String> repo = new Repository<>();
        repo.save(1, "a");

        List<String> all = repo.findAll();
        all.clear();

        assertEquals(1, repo.size());
    }

    @Test
    void deleteRemovesValue() {
        Repository<Integer, String> repo = new Repository<>();
        repo.save(1, "a");

        assertEquals("a", repo.delete(1));
        assertFalse(repo.contains(1));
        assertEquals(0, repo.size());
        assertNull(repo.delete(1));
    }

    @Test
    void nullArgumentsAreRejected() {
        Repository<Integer, String> repo = new Repository<>();

        assertThrows(IllegalArgumentException.class, () -> repo.save(null, "a"));
        assertThrows(IllegalArgumentException.class, () -> repo.save(1, null));
    }
}
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class StudentManager {
    private final ArrayList<Student> students = new ArrayList<>();

    public boolean addStudent(Student student) {
        if (student == null || findById(student.getId()) != null) {
            return false;
        }
        students.add(student);
        return true;
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Student findById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }

    public List<Student> searchByName(String keyword) {
        List<Student> matches = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return matches;
        }
        String normalized = keyword.trim().toLowerCase(Locale.ROOT);
        for (Student student : students) {
            if (student.getName().toLowerCase(Locale.ROOT).contains(normalized)) {
                matches.add(student);
            }
        }
        return matches;
    }

    public List<Student> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllStudents();
        }
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        List<Student> matches = new ArrayList<>();
        for (Student student : students) {
            boolean idMatches = String.valueOf(student.getId()).contains(normalized);
            boolean nameMatches = student.getName().toLowerCase(Locale.ROOT).contains(normalized);
            boolean courseMatches = student.getCourse().toLowerCase(Locale.ROOT).contains(normalized);
            if (idMatches || nameMatches || courseMatches) {
                matches.add(student);
            }
        }
        return matches;
    }

    public Student deleteById(int id) {
        Iterator<Student> iterator = students.iterator();
        while (iterator.hasNext()) {
            Student student = iterator.next();
            if (student.getId() == id) {
                iterator.remove();
                return student;
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return students.isEmpty();
    }

    public int count() {
        return students.size();
    }
}

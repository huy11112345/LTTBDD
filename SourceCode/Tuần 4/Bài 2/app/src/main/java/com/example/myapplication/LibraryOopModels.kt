package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// =========================================================================
// HỆ THỐNG QUẢN LÝ THƯ VIỆN - ÁP DỤNG ĐẦY ĐỦ 4 ĐẶC TRƯNG CỦA OOP:
// 1. Trừu tượng (Abstraction): interface Borrowable, abstract class LibraryItem, Person
// 2. Đóng gói (Encapsulation): thuộc tính private + getter/method kiểm soát truy cập
// 3. Kế thừa (Inheritance): Book -> TextBook / ReferenceBook; Person -> Student
// 4. Đa hình (Polymorphism): override phương thức mô tả + overload phương thức tìm kiếm
// =========================================================================

// [1. TÍNH TRỪU TƯỢNG] Interface quy định hành vi mượn / trả tài liệu
interface Borrowable {
    val isBorrowed: Boolean
    val borrowerName: String?
    fun markAsBorrowed(studentName: String)
    fun markAsReturned()
}

// [1. TÍNH TRỪU TƯỢNG] Lớp trừu tượng cho mọi tài liệu trong thư viện
abstract class LibraryItem(
    val id: String,
    initialTitle: String,
    initialAuthor: String
) {
    // [2. TÍNH ĐÓNG GÓI] Dữ liệu được che giấu bằng private
    private var _title: String by mutableStateOf(initialTitle)
    private var _author: String by mutableStateOf(initialAuthor)

    val title: String
        get() = _title

    val author: String
        get() = _author

    abstract fun getCategoryName(): String
    abstract fun getBookInfo(): String
}

// [3. TÍNH KẾ THỪA] Lớp Book kế thừa LibraryItem và thực thi Borrowable
open class Book(
    id: String,
    title: String,
    author: String
) : LibraryItem(id, title, author), Borrowable {

    private var _isBorrowed: Boolean by mutableStateOf(false)
    private var _borrowerName: String? by mutableStateOf(null)

    override val isBorrowed: Boolean
        get() = _isBorrowed

    override val borrowerName: String?
        get() = _borrowerName

    override fun markAsBorrowed(studentName: String) {
        _isBorrowed = true
        _borrowerName = studentName
    }

    override fun markAsReturned() {
        _isBorrowed = false
        _borrowerName = null
    }

    override fun getCategoryName(): String = "Sách chung"

    override fun getBookInfo(): String = "$title — Tác giả: $author"
}

// [3. TÍNH KẾ THỪA & 4. TÍNH ĐA HÌNH] Sách giáo trình ghi đè (override) hành vi lớp cha
class TextBook(
    id: String,
    title: String,
    author: String,
    private val subjectName: String
) : Book(id, title, author) {
    override fun getCategoryName(): String = "Giáo trình"

    override fun getBookInfo(): String {
        return "[Giáo trình $subjectName] $title — TG: $author"
    }
}

// [3. TÍNH KẾ THỪA & 4. TÍNH ĐA HÌNH] Sách tham khảo ghi đè (override) hành vi lớp cha
class ReferenceBook(
    id: String,
    title: String,
    author: String,
    private val fieldName: String
) : Book(id, title, author) {
    override fun getCategoryName(): String = "Tham khảo"

    override fun getBookInfo(): String {
        return "[Tham khảo $fieldName] $title — TG: $author"
    }
}

// [1. TÍNH TRỪU TƯỢNG] Lớp trừu tượng cho người dùng trong hệ thống
abstract class Person(
    val id: String,
    initialName: String
) {
    private var _name: String by mutableStateOf(initialName)

    val name: String
        get() = _name

    fun updateName(newName: String) {
        if (newName.isNotBlank()) {
            _name = newName.trim()
        }
    }

    abstract fun getProfileSummary(): String
}

// [3. TÍNH KẾ THỪA & 2. TÍNH ĐÓNG GÓI] Sinh viên kế thừa từ Person, đóng gói danh sách sách mượn
class Student(
    id: String,
    name: String,
    val studentCode: String
) : Person(id, name) {

    private val _borrowedBookIds = mutableStateListOf<String>()

    val borrowedBookIds: List<String>
        get() = _borrowedBookIds

    fun addBorrowedBookId(bookId: String) {
        if (bookId !in _borrowedBookIds) {
            _borrowedBookIds.add(bookId)
        }
    }

    fun removeBorrowedBookId(bookId: String) {
        _borrowedBookIds.remove(bookId)
    }

    // [4. TÍNH ĐA HÌNH] Ghi đè phương thức của Person
    override fun getProfileSummary(): String {
        return "MSSV: $studentCode · Đang mượn ${_borrowedBookIds.size} quyển"
    }
}

// [2. TÍNH ĐÓNG GÓI] Lớp điều phối trung tâm đóng gói toàn bộ nghiệp vụ thư viện
class LibraryManager {
    private val _books = mutableStateListOf<Book>()
    private val _students = mutableStateListOf<Student>()
    private var _selectedStudentIndex by mutableIntStateOf(0)

    val books: List<Book>
        get() = _books

    val students: List<Student>
        get() = _students

    val currentStudent: Student
        get() = _students[_selectedStudentIndex]

    init {
        val book1 = TextBook("B01", "Sách 01", "TS. Nguyễn Văn Minh", "Lập trình Di động")
        val book2 = ReferenceBook("B02", "Sách 02", "ThS. Trần Quốc Bảo", "Kiến trúc OOP")
        val book3 = TextBook("B03", "Sách 03", "PGS. Lê Hoàng Nam", "Cấu trúc Dữ liệu")
        val book4 = ReferenceBook("B04", "Sách 04", "KS. Phạm Thu Hà", "Jetpack Compose UI")
        _books.addAll(listOf(book1, book2, book3, book4))

        val svA = Student("SV01", "Nguyen Van A", "077206001")
        val svB = Student("SV02", "Tran Thi B", "077206002")
        val svC = Student("SV03", "Le Van C", "077206003")
        _students.addAll(listOf(svA, svB, svC))

        // Khởi tạo sẵn Sách 01 và Sách 02 cho Nguyen Van A đúng theo hình mẫu
        borrowBook(svA, book1)
        borrowBook(svA, book2)
        borrowBook(svB, book3)
    }

    fun selectStudent(student: Student) {
        val idx = _students.indexOfFirst { it.id == student.id }
        if (idx >= 0) {
            _selectedStudentIndex = idx
        }
    }

    fun getBorrowedBooksOf(student: Student): List<Book> {
        val result = mutableListOf<Book>()
        for (bookId in student.borrowedBookIds) {
            val found = _books.firstOrNull { it.id == bookId }
            if (found != null) {
                result.add(found)
            }
        }
        return result
    }

    // [4. TÍNH ĐA HÌNH - Method Overloading] Tìm sách theo trạng thái còn sẵn
    fun findBooks(onlyAvailable: Boolean): List<Book> {
        if (!onlyAvailable) return _books
        return _books.filter { !it.isBorrowed }
    }

    // [4. TÍNH ĐA HÌNH - Method Overloading] Tìm sách theo từ khóa tên sách
    fun findBooks(keyword: String): List<Book> {
        val clean = keyword.trim()
        if (clean.isEmpty()) return _books
        return _books.filter { it.title.contains(clean, ignoreCase = true) }
    }

    fun borrowBook(student: Student, book: Book) {
        if (!book.isBorrowed) {
            book.markAsBorrowed(student.name)
            student.addBorrowedBookId(book.id)
        }
    }

    fun returnBook(student: Student, book: Book) {
        book.markAsReturned()
        student.removeBorrowedBookId(book.id)
    }

    fun addBook(title: String, author: String, extraTopic: String, isTextBook: Boolean) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val nextCode = String.format("B%02d", _books.size + 1)
        val cleanAuthor = author.trim().ifEmpty { "Giảng viên UTH" }
        val cleanTopic = extraTopic.trim().ifEmpty { "CNTT" }

        val newBook: Book = if (isTextBook) {
            TextBook(nextCode, cleanTitle, cleanAuthor, cleanTopic)
        } else {
            ReferenceBook(nextCode, cleanTitle, cleanAuthor, cleanTopic)
        }
        _books.add(newBook)
    }

    fun addStudent(name: String, studentCode: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val nextId = String.format("SV%02d", _students.size + 1)
        val cleanCode = studentCode.trim().ifEmpty { "0772060${_students.size + 1}" }
        val created = Student(nextId, cleanName, cleanCode)
        _students.add(created)
        _selectedStudentIndex = _students.lastIndex
    }
}

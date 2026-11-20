package com.example.myapplication

import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

// =====================================================================
// 1. DTO — ánh xạ đúng JSON trả về từ https://share.tryapps.store/mock/teach/tasks
// =====================================================================
data class SubTaskDto(
    @SerializedName("title") val title: String?,
    @SerializedName("done") val done: Boolean
)

data class TaskDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String?,
    @SerializedName("note") val note: String?,
    @SerializedName("category") val category: String?,
    @SerializedName("date") val date: String?,
    @SerializedName("time") val time: String?,
    @SerializedName("priority") val priority: String?,
    @SerializedName("remind") val remind: Boolean,
    @SerializedName("done") val done: Boolean,
    @SerializedName("subtasks") val subtasks: List<SubTaskDto>?
)

// =====================================================================
// 2. DOMAIN MODEL — dữ liệu sạch (non-null) cho tầng UI
// =====================================================================
enum class TaskCategory(val apiValue: String, val label: String) {
    STUDY("study", "Học tập"),
    LIFE("life", "Cuộc sống");

    companion object {
        fun from(value: String?): TaskCategory = entries.firstOrNull { it.apiValue == value } ?: STUDY
    }
}

enum class TaskPriority(val apiValue: String, val label: String) {
    HIGH("high", "Ưu tiên cao"),
    MEDIUM("medium", "Ưu tiên vừa"),
    LOW("low", "Ưu tiên thấp");

    companion object {
        fun from(value: String?): TaskPriority = entries.firstOrNull { it.apiValue == value } ?: MEDIUM
    }
}

data class SubTask(val title: String, val done: Boolean)

data class SmartTask(
    val id: Int,
    val title: String,
    val note: String,
    val category: TaskCategory,
    val date: String,
    val time: String,
    val priority: TaskPriority,
    val remind: Boolean,
    val done: Boolean,
    val subtasks: List<SubTask>
)

fun TaskDto.toDomain(): SmartTask = SmartTask(
    id = id,
    title = title.orEmpty(),
    note = note.orEmpty(),
    category = TaskCategory.from(category),
    date = date.orEmpty(),
    time = time.orEmpty(),
    priority = TaskPriority.from(priority),
    remind = remind,
    done = done,
    subtasks = subtasks.orEmpty().map { SubTask(it.title.orEmpty(), it.done) }
)

fun List<SubTask>.toPatchBody(): List<Map<String, Any>> = map { mapOf("title" to it.title, "done" to it.done) }

// =====================================================================
// 3. RETROFIT SERVICE — các endpoint dùng trong flow Trang chủ / Danh sách / Chi tiết
// =====================================================================
interface SmartTasksApi {
    @GET("mock/teach/tasks")
    suspend fun getTasks(): List<TaskDto>

    @GET("mock/teach/tasks/{id}")
    suspend fun getTask(@Path("id") id: Int): TaskDto

    @POST("mock/teach/tasks")
    suspend fun createTask(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<ResponseBody>

    @PATCH("mock/teach/tasks/{id}")
    suspend fun patchTask(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<ResponseBody>

    @DELETE("mock/teach/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<ResponseBody>
}

// =====================================================================
// 4. RETROFIT CLIENT — OkHttp Interceptor tự gắn "Authorization: Bearer <token>"
//    Tương đương: curl "https://share.tryapps.store/mock/teach/tasks" -H "Authorization: Bearer TuanTruong-uth-student"
// =====================================================================
object SmartTasksClient {
    const val BASE_URL = "https://share.tryapps.store/"
    const val BEARER_TOKEN = "TuanTruong-uth-student"

    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $BEARER_TOKEN")
            .header("Accept", "application/json")
            .build()
        chain.proceed(request)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: SmartTasksApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SmartTasksApi::class.java)
    }
}

// =====================================================================
// 5. REPOSITORY — mọi request chạy trên Dispatchers.IO (asynchronous, không chặn Main thread)
// =====================================================================
class SmartTasksRepository(private val api: SmartTasksApi = SmartTasksClient.api) {

    private suspend inline fun <T> safeApiCall(crossinline block: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(block())
            } catch (e: CancellationException) {
                throw e // Không nuốt CancellationException để coroutine huỷ đúng cách
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchTasks(): Result<List<SmartTask>> = safeApiCall {
        api.getTasks().map { it.toDomain() }
    }

    suspend fun fetchTaskDetail(id: Int): Result<SmartTask> = safeApiCall {
        api.getTask(id).toDomain()
    }

    suspend fun patchTask(id: Int, body: Map<String, Any>): Result<Unit> = safeApiCall {
        val response = api.patchTask(id, body)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun createTask(task: SmartTask): Result<Unit> = safeApiCall {
        val response = api.createTask(
            mapOf(
                "title" to task.title,
                "note" to task.note,
                "category" to task.category.apiValue,
                "date" to task.date,
                "time" to task.time,
                "priority" to task.priority.apiValue,
                "remind" to task.remind,
                "done" to task.done,
                "subtasks" to task.subtasks.toPatchBody()
            )
        )
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun deleteTask(id: Int): Result<Unit> = safeApiCall {
        val response = api.deleteTask(id)
        if (!response.isSuccessful) throw HttpException(response)
    }
}

fun Throwable.toFriendlyMessage(): String = when (this) {
    is UnknownHostException -> "Không có kết nối Internet"
    is SocketTimeoutException -> "Máy chủ phản hồi quá lâu (timeout)"
    is HttpException -> when (code()) {
        401 -> "Lỗi 401: Bearer token không hợp lệ"
        404 -> "Lỗi 404: Không tìm thấy dữ liệu"
        else -> "Lỗi HTTP ${code()}"
    }
    else -> localizedMessage ?: "Lỗi không xác định"
}

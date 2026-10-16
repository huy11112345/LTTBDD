package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                GradeClassificationScreen()
            }
        }
    }
}

// 2. Viết hàm nhận vào điểm và trả về xếp loại bằng if / else
fun classifyScore(score: Double): String {
    if (score < 0.0 || score > 10.0) {
        return "Không hợp lệ"
    } else if (score >= 8.0) {
        return "Giỏi"
    } else if (score >= 6.5) {
        return "Khá"
    } else if (score >= 5.0) {
        return "Trung bình"
    } else {
        return "Yếu"
    }
}

// 3. Màu chữ của xếp loại chọn bằng câu lệnh if / else
fun getRankTextColor(rank: String): Color {
    if (rank == "Giỏi") {
        return Color(0xFF2E7D32)
    } else if (rank == "Khá") {
        return Color(0xFF1565C0)
    } else if (rank == "Trung bình") {
        return Color(0xFFB45309)
    } else if (rank == "Yếu") {
        return Color(0xFFC62828)
    } else {
        return Color(0xFF616161)
    }
}

// Màu nền nhãn xếp loại chọn bằng câu lệnh if / else
fun getRankBackgroundColor(rank: String): Color {
    if (rank == "Giỏi") {
        return Color(0xFFE8F5E9)
    } else if (rank == "Khá") {
        return Color(0xFFE3F2FD)
    } else if (rank == "Trung bình") {
        return Color(0xFFFFF8E1)
    } else if (rank == "Yếu") {
        return Color(0xFFFFEBEE)
    } else {
        return Color(0xFFEEEEEE)
    }
}

private fun formatScoreText(score: Double): String {
    if (score % 1.0 == 0.0) {
        return score.toInt().toString()
    } else {
        return score.toString()
    }
}

@Composable
fun GradeClassificationScreen() {
    // 1. Khai báo biến điểm có giá trị 8.5
    val mainScore = 8.5
    val mainRank = classifyScore(mainScore)

    // 4. Phần "Kiểm tra thêm": danh sách các điểm 9, 7, 5.5, 3 và 11
    val extraScores = listOf(9.0, 7.0, 5.5, 3.0, 11.0)

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF284373))
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Xếp loại học lực",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        containerColor = Color(0xFFF3F5F8)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Thẻ hiển thị điểm chính (8.5)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(
                        width = 1.dp,
                        color = Color(0xFFE5E8EC),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Điểm trung bình",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "$mainScore",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(getRankBackgroundColor(mainRank))
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mainRank,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = getRankTextColor(mainRank)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Tiêu đề phần Kiểm tra thêm
            Text(
                text = "KIỂM TRA THÊM",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bảng kiểm tra thêm với các điểm 9, 7, 5.5, 3 và 11
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(
                        width = 1.dp,
                        color = Color(0xFFE5E8EC),
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    for (index in extraScores.indices) {
                        val itemScore = extraScores[index]
                        val itemRank = classifyScore(itemScore)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Điểm ${formatScoreText(itemScore)}",
                                fontSize = 14.sp,
                                color = Color(0xFF334155)
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(getRankBackgroundColor(itemRank))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = itemRank,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = getRankTextColor(itemRank)
                                )
                            }
                        }

                        if (index < extraScores.size - 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Color(0xFFF1F5F9))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GradeClassificationScreenPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        GradeClassificationScreen()
    }
}

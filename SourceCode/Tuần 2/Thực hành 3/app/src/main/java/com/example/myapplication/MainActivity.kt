package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                CalculatorScreen()
            }
        }
    }
}

private data class MathOperator(
    val symbol: String,
    val color: Color
)

private val operators = listOf(
    MathOperator("+", Color(0xFFE04843)),
    MathOperator("-", Color(0xFFE3AC47)),
    MathOperator("*", Color(0xFF5A3EE5)),
    MathOperator("/", Color(0xFF222222))
)

@Composable
fun CalculatorScreen() {
    var firstNumber by rememberSaveable { mutableStateOf("") }
    var secondNumber by rememberSaveable { mutableStateOf("") }
    var selectedOperator by rememberSaveable { mutableStateOf<String?>(null) }

    val resultValue = remember(firstNumber, secondNumber, selectedOperator) {
        calculateResult(firstNumber, secondNumber, selectedOperator)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(110.dp))

        // Tiêu đề màn hình
        Text(
            text = "Thực hành 03",
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1F1F1F)
        )

        Spacer(modifier = Modifier.height(56.dp))

        // Ô nhập số thứ nhất
        NumberInputField(
            value = firstNumber,
            onValueChange = { firstNumber = it },
            placeholder = "Nhập số thứ nhất"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Hàng nút chọn phép toán (+, -, *, /)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            operators.forEach { op ->
                val isSelected = selectedOperator == op.symbol
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(op.color)
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    width = 2.dp,
                                    color = Color.Black,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable {
                            selectedOperator = op.symbol
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = op.symbol,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Ô nhập số thứ hai
        NumberInputField(
            value = secondNumber,
            onValueChange = { secondNumber = it },
            placeholder = "Nhập số thứ hai"
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Hiển thị kết quả ngay lập tức
        Text(
            text = if (resultValue.isEmpty()) "Kết quả:" else "Kết quả: $resultValue",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = if (resultValue.startsWith("Không") || resultValue.startsWith("Dữ liệu")) {
                Color(0xFFD32F2F)
            } else {
                Color(0xFF1F1F1F)
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun NumberInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyle(
            fontSize = 16.sp,
            color = Color(0xFF1F1F1F)
        ),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 15.sp,
                color = Color(0xFF9E9E9E)
            )
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = Color(0xFF1F1F1F),
            unfocusedTextColor = Color(0xFF1F1F1F),
            focusedBorderColor = Color(0xFF757575),
            unfocusedBorderColor = Color(0xFFC4C4C4)
        )
    )
}

private fun calculateResult(
    firstInput: String,
    secondInput: String,
    operator: String?
): String {
    if (operator == null || firstInput.isBlank() || secondInput.isBlank()) {
        return ""
    }

    val num1 = firstInput.trim().replace(',', '.').toDoubleOrNull()
    val num2 = secondInput.trim().replace(',', '.').toDoubleOrNull()

    if (num1 == null || num2 == null) {
        return "Dữ liệu nhập không hợp lệ"
    }

    return when (operator) {
        "+" -> formatNumber(num1 + num2)
        "-" -> formatNumber(num1 - num2)
        "*" -> formatNumber(num1 * num2)
        "/" -> {
            if (num2 == 0.0) {
                "Không thể chia cho 0"
            } else {
                formatNumber(num1 / num2)
            }
        }
        else -> ""
    }
}

private fun formatNumber(value: Double): String {
    val clean = if (value == 0.0) 0.0 else value
    if (clean % 1.0 == 0.0 && clean >= Long.MIN_VALUE.toDouble() && clean <= Long.MAX_VALUE.toDouble()) {
        return clean.toLong().toString()
    }
    return BigDecimal.valueOf(clean)
        .setScale(6, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CalculatorScreenPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        CalculatorScreen()
    }
}

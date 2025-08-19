package com.example.restaurantchileno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.restaurantchileno.ui.theme.RestaurantchilenoTheme
import java.text.NumberFormat
import java.util.*

// Data class to represent a food item
data class FoodItem(
    val id: Int,
    val name: String,
    val price: Double,
    val imageResId: Int,
    var quantity: Int = 0
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RestaurantchilenoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RestaurantApp()
                }
            }
        }
    }
}

@Composable
fun RestaurantApp() {
    // Sample food items
    val foodItems = remember {
        mutableStateListOf(
            FoodItem(1, "Pastel de Choclo", 12000.0, R.drawable.pastel_choclo, 3),
            FoodItem(2, "Cazuela", 10000.0, R.drawable.cazuela, 1)
            // Add more items as needed
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Logo
        RestaurantLogo()

        Spacer(modifier = Modifier.height(16.dp))

        // Food items list
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(foodItems) { foodItem ->
                FoodItemRow(
                    foodItem = foodItem,
                    onQuantityChange = { newQuantity ->
                        val index = foodItems.indexOf(foodItem)
                        foodItems[index] = foodItem.copy(quantity = newQuantity)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Order summary
        OrderSummary(foodItems)
    }
}

@Composable
fun RestaurantLogo() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Use a placeholder for the logo since we don't have the actual resource
        Image(
            painter = painterResource(id = R.drawable.restaurant_logo),
            contentDescription = "Restaurant Logo",
            modifier = Modifier
                .height(100.dp)
                .fillMaxWidth(),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun FoodItemRow(
    foodItem: FoodItem,
    onQuantityChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Food image
        Image(
            painter = painterResource(id = foodItem.imageResId),
            contentDescription = foodItem.name,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Food details
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = foodItem.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cant.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Quantity TextField
                var textState by remember { mutableStateOf(foodItem.quantity.toString()) }

                OutlinedTextField(
                    value = textState,
                    onValueChange = { newValue ->
                        // Only allow numeric input
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            textState = newValue
                            onQuantityChange(newValue.toIntOrNull() ?: 0)
                        }
                    },
                    modifier = Modifier
                        .width(60.dp)
                        .height(50.dp),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                )
            }
        }

        // Price
        Text(
            text = formatPrice(foodItem.price * foodItem.quantity),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OrderSummary(foodItems: List<FoodItem>) {
    val subtotal = foodItems.sumOf { it.price * it.quantity }
    val tipPercentage = 0.10  // 10% tip
    val tipAmount = subtotal * tipPercentage
    val total = subtotal + tipAmount

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        Divider()

        Spacer(modifier = Modifier.height(16.dp))

        // Subtotal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Comida",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = formatPrice(subtotal),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tip row with checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                var tipEnabled by remember { mutableStateOf(true) }

                Checkbox(
                    checked = tipEnabled,
                    onCheckedChange = { tipEnabled = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary
                    )
                )

                Text(
                    text = "Propina",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            val tipEnabled = false
            Text(
                text = formatPrice(if (tipEnabled) tipAmount else 0.0),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Divider()

        Spacer(modifier = Modifier.height(8.dp))

        // Total
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TOTAL",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatPrice(total),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Helper function to format price
fun formatPrice(price: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
    return format.format(price).replace(",00", "")
}

@Preview(showBackground = true)
@Composable
fun RestaurantAppPreview() {
    RestaurantchilenoTheme {
        RestaurantApp()
    }
}
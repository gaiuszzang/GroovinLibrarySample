package io.groovin.librarysample

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.groovin.expandablebox.ExpandableBox
import io.groovin.expandablebox.ExpandableBoxStateValue
import io.groovin.expandablebox.ExpandableBoxSwipeDirection
import io.groovin.expandablebox.rememberExpandableBoxState

data class Car(
    val name: String,
    val brand: String,
    val year: Int,
    val engine: String,
    val price: String
)

val carList = listOf(
    Car("Model S Plaid", "Tesla", 2024, "Electric (Tri-Motor)", "$89,990"),
    Car("911 Turbo S", "Porsche", 2024, "3.8L Biturbo Flat-6", "$216,200"),
    Car("Taycan Turbo GT", "Porsche", 2024, "Electric (Dual-Motor)", "$195,000"),
    Car("Model 3 Performance", "Tesla", 2024, "Electric (Dual-Motor)", "$45,990"),
    Car("Mustang GT500", "Ford", 2024, "5.2L Supercharged V8", "$79,090"),
    Car("Corvette Z06", "Chevrolet", 2024, "5.5L Flat-Plane V8", "$109,295"),
    Car("AMG GT 63 S", "Mercedes-Benz", 2024, "4.0L Biturbo V8", "$161,900"),
    Car("M3 Competition", "BMW", 2024, "3.0L Biturbo Inline-6", "$75,900"),
    Car("RS7 Performance", "Audi", 2024, "4.0L Biturbo V8", "$125,900"),
    Car("NSX Type S", "Acura", 2023, "3.5L Twin-Turbo V6 Hybrid", "$169,500"),
    Car("Giulia Quadrifoglio", "Alfa Romeo", 2024, "2.9L Twin-Turbo V6", "$82,900"),
    Car("F8 Tributo", "Ferrari", 2024, "3.9L Twin-Turbo V8", "$280,000"),
    Car("Huracan Evo", "Lamborghini", 2024, "5.2L Naturally-Aspirated V10", "$261,274"),
    Car("720S", "McLaren", 2024, "4.0L Twin-Turbo V8", "$299,000"),
    Car("Panamera GTS", "Porsche", 2024, "4.0L Biturbo V8", "$127,200"),
    Car("Continental GT Speed", "Bentley", 2024, "6.0L Twin-Turbo W12", "$274,900"),
    Car("DB12", "Aston Martin", 2024, "4.0L Twin-Turbo V8", "$245,000"),
    Car("Urus S", "Lamborghini", 2024, "4.0L Twin-Turbo V8", "$238,450"),
    Car("Cayenne Turbo E-Hybrid", "Porsche", 2024, "4.0L Biturbo V8 Hybrid", "$163,500"),
    Car("GR Supra 3.0", "Toyota", 2024, "3.0L Turbocharged Inline-6", "$58,595"),
)

@Composable
fun ExpandableBoxScreen(onBack: () -> Unit) {
    var selectedCar by remember { mutableStateOf(carList.first()) }
    val expandableState = rememberExpandableBoxState(initialValue = ExpandableBoxStateValue.HalfExpand)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        CarDetailContent(
            car = selectedCar,
            onBack = onBack
        )

        ExpandableBox(
            modifier = Modifier
                .widthIn(min = 120.dp, max = 420.dp)
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            expandableBoxState = expandableState,
            swipeDirection = ExpandableBoxSwipeDirection.SwipeUpToExpand,
            foldHeight = 56.dp,
            halfExpandHeight = 280.dp,
            expandHeight = 520.dp,
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 40.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        )
                    }
                    Text(
                        text = "Select a Car",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                    LazyColumn {
                        items(carList) { car ->
                            CarListItem(
                                car = car,
                                isSelected = car == selectedCar,
                                onClick = { selectedCar = car }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarDetailContent(car: Car, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
            )
        }
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🚗", fontSize = 72.sp)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = car.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = car.brand,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            CarSpecRow("Year", car.year.toString())
            CarSpecRow("Engine", car.engine)
            CarSpecRow("Price", car.price)
        }
    }
}

@Composable
private fun CarSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
    HorizontalDivider()
}

@Composable
private fun CarListItem(car: Car, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = car.name,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 15.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${car.brand} · ${car.year}",
                fontSize = 13.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (isSelected) {
            Text(
                text = "●",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp
            )
        }
    }
}

package com.teka.storemngr.presentation.auth_screens.sign_up

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.teka.storemngr.ui.theme.quicksand

data class CountryCode(
    val name: String,
    val code: String,
    val dialCode: String,
    val flag: String
)

object CountryCodes {
    val countries = listOf(
        CountryCode("Kenya", "KE", "+254", "🇰🇪"),
        CountryCode("United States", "US", "+1", "🇺🇸"),
        CountryCode("United Kingdom", "GB", "+44", "🇬🇧"),
        CountryCode("Canada", "CA", "+1", "🇨🇦"),
        CountryCode("Australia", "AU", "+61", "🇦🇺"),
        CountryCode("South Africa", "ZA", "+27", "🇿🇦"),
        CountryCode("Nigeria", "NG", "+234", "🇳🇬"),
        CountryCode("Ghana", "GH", "+233", "🇬🇭"),
        CountryCode("Uganda", "UG", "+256", "🇺🇬"),
        CountryCode("Tanzania", "TZ", "+255", "🇹🇿"),
        CountryCode("Rwanda", "RW", "+250", "🇷🇼"),
        CountryCode("Ethiopia", "ET", "+251", "🇪🇹"),
        CountryCode("India", "IN", "+91", "🇮🇳"),
        CountryCode("China", "CN", "+86", "🇨🇳"),
        CountryCode("Japan", "JP", "+81", "🇯🇵"),
        CountryCode("Germany", "DE", "+49", "🇩🇪"),
        CountryCode("France", "FR", "+33", "🇫🇷"),
        CountryCode("Brazil", "BR", "+55", "🇧🇷"),
        CountryCode("Mexico", "MX", "+52", "🇲🇽"),
        CountryCode("Spain", "ES", "+34", "🇪🇸"),
        CountryCode("Italy", "IT", "+39", "🇮🇹"),
        CountryCode("Netherlands", "NL", "+31", "🇳🇱"),
        CountryCode("Belgium", "BE", "+32", "🇧🇪"),
        CountryCode("Switzerland", "CH", "+41", "🇨🇭"),
        CountryCode("Sweden", "SE", "+46", "🇸🇪"),
        CountryCode("Norway", "NO", "+47", "🇳🇴"),
        CountryCode("Denmark", "DK", "+45", "🇩🇰"),
        CountryCode("Finland", "FI", "+358", "🇫🇮"),
        CountryCode("Poland", "PL", "+48", "🇵🇱"),
        CountryCode("Portugal", "PT", "+351", "🇵🇹"),
        CountryCode("Greece", "GR", "+30", "🇬🇷"),
        CountryCode("Turkey", "TR", "+90", "🇹🇷"),
        CountryCode("Egypt", "EG", "+20", "🇪🇬"),
        CountryCode("Saudi Arabia", "SA", "+966", "🇸🇦"),
        CountryCode("UAE", "AE", "+971", "🇦🇪"),
        CountryCode("Singapore", "SG", "+65", "🇸🇬"),
        CountryCode("Malaysia", "MY", "+60", "🇲🇾"),
        CountryCode("Philippines", "PH", "+63", "🇵🇭"),
        CountryCode("Thailand", "TH", "+66", "🇹🇭"),
        CountryCode("Indonesia", "ID", "+62", "🇮🇩"),
        CountryCode("Vietnam", "VN", "+84", "🇻🇳"),
        CountryCode("Pakistan", "PK", "+92", "🇵🇰"),
        CountryCode("Bangladesh", "BD", "+880", "🇧🇩"),
        CountryCode("Argentina", "AR", "+54", "🇦🇷"),
        CountryCode("Chile", "CL", "+56", "🇨🇱"),
        CountryCode("Colombia", "CO", "+57", "🇨🇴"),
        CountryCode("Peru", "PE", "+51", "🇵🇪"),
        CountryCode("New Zealand", "NZ", "+64", "🇳🇿"),
    ).sortedBy { it.name }

    fun getDefaultCountry() = countries.find { it.code == "KE" } ?: countries.first()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneInputWithCountryPicker(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    selectedCountry: CountryCode,
    onCountrySelected: (CountryCode) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    var showCountryPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Country Code Selector
            Surface(
                modifier = Modifier
                    .clickable(enabled = enabled) { showCountryPicker = true },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF3F4F6),
                border = if (errorMessage != null) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                } else null
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = selectedCountry.flag,
                        fontSize = 24.sp
                    )
                    Text(
                        text = selectedCountry.dialCode,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1F2937),
                        fontFamily = quicksand
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select country",
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Phone Number Input
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { newValue ->
                    // Remove leading zeros and limit to 9 digits
                    val cleaned = newValue.filter { it.isDigit() }
                        .trimStart('0')
                        .take(9)
                    onPhoneNumberChange(cleaned)
                },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "712345678",
                        color = Color(0xFF9CA3AF),
                        fontFamily = quicksand
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = quicksand
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF3F4F6),
                    unfocusedContainerColor = Color(0xFFF3F4F6),
                    disabledContainerColor = Color(0xFFF3F4F6),
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    errorBorderColor = MaterialTheme.colorScheme.error,
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = enabled,
                isError = errorMessage != null,
                singleLine = true
            )
        }

        // Error Message
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontFamily = quicksand,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }

    // Country Picker Dialog
    if (showCountryPicker) {
        CountryPickerDialog(
            onDismiss = { showCountryPicker = false },
            onCountrySelected = { country ->
                onCountrySelected(country)
                showCountryPicker = false
            }
        )
    }
}

@Composable
fun CountryPickerDialog(
    onDismiss: () -> Unit,
    onCountrySelected: (CountryCode) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredCountries = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            CountryCodes.countries
        } else {
            CountryCodes.countries.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.dialCode.contains(searchQuery) ||
                        it.code.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Text(
                    text = "Select Country",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937),
                    fontFamily = quicksand,
                    modifier = Modifier.padding(16.dp)
                )

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = {
                        Text(
                            text = "Search country...",
                            color = Color(0xFF9CA3AF),
                            fontFamily = quicksand
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF6B7280)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF3F4F6),
                        unfocusedContainerColor = Color(0xFFF3F4F6),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Country List
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredCountries) { country ->
                        CountryItem(
                            country = country,
                            onClick = { onCountrySelected(country) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CountryItem(
    country: CountryCode,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = country.flag,
            fontSize = 28.sp
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = country.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1F2937),
                fontFamily = quicksand
            )
            Text(
                text = country.code,
                fontSize = 12.sp,
                color = Color(0xFF6B7280),
                fontFamily = quicksand
            )
        }
        Text(
            text = country.dialCode,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF6B7280),
            fontFamily = quicksand
        )
    }
}
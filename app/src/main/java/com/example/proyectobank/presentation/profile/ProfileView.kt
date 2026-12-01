package com.example.proyectobank.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.proyectobank.R
import com.example.proyectobank.presentation.components.BankButton
import com.example.proyectobank.presentation.components.BankTextField

@Composable
fun ShowProfile(
    documentNumber: String,
    navController: NavController,
    viewModel: ProfileViewModel = viewModel()
) {
    viewModel.loadUser(documentNumber)

    val errorMessage = when (viewModel.error.value) {
        ProfileError.EMPTY_FIELDS -> stringResource(id = R.string.error_empty_fields)
        ProfileError.INVALID_PHONE -> stringResource(id = R.string.error_invalid_phone)
        ProfileError.USER_NOT_FOUND -> stringResource(id = R.string.error_user_not_found)
        ProfileError.CONNECTION_ERROR -> stringResource(id = R.string.error_connection)
        null -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.profile_title),
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.profile_document, viewModel.documentNumber.value),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        BankTextField(
            value = viewModel.firstName.value,
            onValueChange = { viewModel.changeFirstName(it) },
            label = stringResource(id = R.string.label_first_name),
            keyboardType = KeyboardType.Text,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(10.dp))

        BankTextField(
            value = viewModel.lastName.value,
            onValueChange = { viewModel.changeLastName(it) },
            label = stringResource(id = R.string.label_last_name),
            keyboardType = KeyboardType.Text,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(10.dp))

        BankTextField(
            value = viewModel.email.value,
            onValueChange = { viewModel.changeEmail(it) },
            label = stringResource(id = R.string.label_email),
            keyboardType = KeyboardType.Email,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(10.dp))

        BankTextField(
            value = viewModel.phoneNumber.value,
            onValueChange = { viewModel.changePhoneNumber(it) },
            label = stringResource(id = R.string.label_phone_number),
            keyboardType = KeyboardType.Phone,
            isError = errorMessage != null
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = colorResource(id = R.color.errorText),
                fontSize = 12.sp
            )
        }

        if (viewModel.isSaved.value) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(id = R.string.profile_saved),
                color = colorResource(id = R.color.successText),
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        BankButton(
            text = stringResource(id = R.string.profile_save_button),
            enabled = !viewModel.isLoading.value,
            onClick = { viewModel.saveChanges() }
        )

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text(text = stringResource(id = R.string.profile_back_button))
        }

        TextButton(onClick = { navController.popBackStack("login", false) }) {
            Text(
                text = stringResource(id = R.string.profile_logout_button),
                color = colorResource(id = R.color.errorText)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TestProfileView() {
    val navController = rememberNavController()
    ShowProfile(documentNumber = "", navController = navController)
}

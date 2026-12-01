package com.example.proyectobank.presentation.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
fun ShowRegister(
    viewModel: RegisterViewModel = viewModel(),
    navController: NavController
) {
    val documentNumber = viewModel.documentNumber.value
    val firstName = viewModel.firstName.value
    val lastName = viewModel.lastName.value
    val email = viewModel.email.value
    val phoneNumber = viewModel.phoneNumber.value
    val password = viewModel.password.value
    val confirmPassword = viewModel.confirmPassword.value

    val errorMessage = when (viewModel.error.value) {
        RegisterError.EMPTY_FIELDS -> stringResource(id = R.string.error_empty_fields)
        RegisterError.INVALID_DOCUMENT -> stringResource(id = R.string.error_invalid_document)
        RegisterError.INVALID_PHONE -> stringResource(id = R.string.error_invalid_phone)
        RegisterError.PASSWORDS_DO_NOT_MATCH -> stringResource(id = R.string.error_passwords_do_not_match)
        RegisterError.USER_ALREADY_EXISTS -> stringResource(id = R.string.error_user_already_exists)
        RegisterError.CONNECTION_ERROR -> stringResource(id = R.string.error_connection)
        null -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.register_title),
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.register_subtitle),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        BankTextField(
            value = documentNumber,
            onValueChange = { viewModel.changeDocumentNumber(it) },
            label = stringResource(id = R.string.label_document_number),
            keyboardType = KeyboardType.Number,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            BankTextField(
                value = firstName,
                onValueChange = { viewModel.changeFirstName(it) },
                label = stringResource(id = R.string.label_first_name),
                keyboardType = KeyboardType.Text,
                isError = errorMessage != null,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(8.dp))
            BankTextField(
                value = lastName,
                onValueChange = { viewModel.changeLastName(it) },
                label = stringResource(id = R.string.label_last_name),
                keyboardType = KeyboardType.Text,
                isError = errorMessage != null,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        BankTextField(
            value = email,
            onValueChange = { viewModel.changeEmail(it) },
            label = stringResource(id = R.string.label_email),
            keyboardType = KeyboardType.Email,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(10.dp))

        BankTextField(
            value = phoneNumber,
            onValueChange = { viewModel.changePhoneNumber(it) },
            label = stringResource(id = R.string.label_phone_number),
            keyboardType = KeyboardType.Phone,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(10.dp))

        BankTextField(
            value = password,
            onValueChange = { viewModel.changePassword(it) },
            label = stringResource(id = R.string.label_password),
            keyboardType = KeyboardType.Password,
            isPassword = true,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(10.dp))

        BankTextField(
            value = confirmPassword,
            onValueChange = { viewModel.changeConfirmPassword(it) },
            label = stringResource(id = R.string.label_confirm_password),
            keyboardType = KeyboardType.Password,
            isPassword = true,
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

        Spacer(modifier = Modifier.height(20.dp))
        BankButton(
            text = stringResource(id = R.string.button_register),
            enabled = !viewModel.isLoading.value,
            onClick = {
                viewModel.register {
                    navController.popBackStack()
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text(text = stringResource(id = R.string.register_have_account))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TestRegisterView() {
    val navController = rememberNavController()
    ShowRegister(navController = navController)
}

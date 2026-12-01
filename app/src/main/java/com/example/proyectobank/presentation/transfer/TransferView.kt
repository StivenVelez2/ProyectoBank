package com.example.proyectobank.presentation.transfer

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
fun ShowTransfer(
    documentNumber: String,
    navController: NavController,
    viewModel: TransferViewModel = viewModel()
) {
    val destinationDocument = viewModel.destinationDocument.value
    val amount = viewModel.amount.value

    val errorMessage = when (viewModel.error.value) {
        TransferError.EMPTY_FIELDS -> stringResource(id = R.string.error_empty_fields)
        TransferError.INVALID_DOCUMENT -> stringResource(id = R.string.error_invalid_document)
        TransferError.SAME_ACCOUNT -> stringResource(id = R.string.error_same_account)
        TransferError.INVALID_AMOUNT -> stringResource(id = R.string.error_invalid_amount)
        TransferError.DESTINATION_NOT_FOUND -> stringResource(id = R.string.error_destination_not_found)
        TransferError.INSUFFICIENT_FUNDS -> stringResource(id = R.string.error_insufficient_funds)
        TransferError.CONNECTION_ERROR -> stringResource(id = R.string.error_connection)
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
            text = stringResource(id = R.string.transfer_title),
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.transfer_subtitle),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(32.dp))

        BankTextField(
            value = destinationDocument,
            onValueChange = { viewModel.changeDestinationDocument(it) },
            label = stringResource(id = R.string.label_destination_document),
            keyboardType = KeyboardType.Number,
            isError = errorMessage != null
        )
        Spacer(modifier = Modifier.height(16.dp))
        BankTextField(
            value = amount,
            onValueChange = { viewModel.changeAmount(it) },
            label = stringResource(id = R.string.label_amount),
            keyboardType = KeyboardType.Decimal,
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

        Spacer(modifier = Modifier.height(24.dp))
        BankButton(
            text = stringResource(id = R.string.button_transfer),
            enabled = !viewModel.isLoading.value,
            onClick = {
                viewModel.transfer(documentNumber) {
                    navController.popBackStack("home/{documentNumber}", true)
                    navController.navigate("home/$documentNumber")
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text(text = stringResource(id = R.string.button_cancel))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TestTransferView() {
    val navController = rememberNavController()
    ShowTransfer(documentNumber = "", navController = navController)
}

package com.example.proyectobank.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.proyectobank.R
import com.example.proyectobank.domain.model.Transaction
import com.example.proyectobank.presentation.components.BankButton

@Composable
fun ShowHome(
    documentNumber: String,
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    viewModel.loadData(documentNumber)

    val account = viewModel.account.value
    val transactions = viewModel.transactions.value
    val isLoading = viewModel.isLoading.value

    val errorMessage = when (viewModel.error.value) {
        HomeError.ACCOUNT_NOT_FOUND -> stringResource(id = R.string.home_account_not_found)
        HomeError.CONNECTION_ERROR -> stringResource(id = R.string.error_connection)
        null -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(id = R.string.home_title),
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Text(
                text = stringResource(id = R.string.home_loading),
                fontSize = 14.sp
            )
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = colorResource(id = R.color.errorText),
                fontSize = 14.sp
            )
        }

        if (account.accountNumber.isNotEmpty()) {
            Text(
                text = stringResource(id = R.string.home_balance_label),
                fontSize = 14.sp
            )
            Text(
                text = stringResource(id = R.string.home_balance_value, account.balance.toLong()),
                fontSize = 32.sp
            )
            Text(
                text = stringResource(id = R.string.home_account_number, account.accountNumber),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            BankButton(
                text = stringResource(id = R.string.home_transfer_button),
                onClick = { navController.navigate("transfer/$documentNumber") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            BankButton(
                text = stringResource(id = R.string.home_profile_button),
                onClick = { navController.navigate("profile/$documentNumber") }
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(id = R.string.home_transactions_title),
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (transactions.isEmpty() && !isLoading) {
                Text(
                    text = stringResource(id = R.string.home_no_transactions),
                    fontSize = 14.sp
                )
            }

            for (transaction in transactions) {
                TransactionItem(
                    transaction = transaction,
                    myAccountNumber = account.accountNumber
                )
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    myAccountNumber: String
) {
    val isOutgoing = transaction.originAccountNumber == myAccountNumber
    val amount = transaction.amount.toLong()

    val description = if (isOutgoing) {
        stringResource(id = R.string.transaction_sent, transaction.destinationAccountNumber)
    } else {
        stringResource(id = R.string.transaction_received, transaction.originAccountNumber)
    }
    val amountText = if (isOutgoing) {
        stringResource(id = R.string.transaction_amount_sent, amount)
    } else {
        stringResource(id = R.string.transaction_amount_received, amount)
    }
    val amountColor = if (isOutgoing) {
        colorResource(id = R.color.errorText)
    } else {
        colorResource(id = R.color.successText)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = description,
            fontSize = 14.sp
        )
        Text(
            text = amountText,
            color = amountColor,
            fontSize = 14.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TestHomeView() {
    val navController = rememberNavController()
    ShowHome(documentNumber = "", navController = navController)
}

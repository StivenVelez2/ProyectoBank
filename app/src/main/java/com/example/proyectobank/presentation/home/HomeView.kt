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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectobank.R
import com.example.proyectobank.domain.model.Account
import com.example.proyectobank.domain.model.Transaction
import com.example.proyectobank.presentation.components.BankButton
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ShowHome(
    documentNumber: String,
    viewModel: HomeViewModel = viewModel(),
    onTransferClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    LaunchedEffect(documentNumber) {
        viewModel.loadData(documentNumber)
    }

    HomeContent(
        account = viewModel.account.value,
        transactions = viewModel.transactions.value,
        isLoading = viewModel.isLoading.value,
        hasError = viewModel.hasError.value,
        onTransferClick = onTransferClick,
        onProfileClick = onProfileClick
    )
}

@Composable
private fun HomeContent(
    account: Account,
    transactions: List<Transaction>,
    isLoading: Boolean,
    hasError: Boolean,
    onTransferClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"))
    }
    val dateFormat = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = stringResource(id = R.string.home_title),
                fontSize = 28.sp
            )
        }

        if (isLoading && account.accountNumber.isEmpty()) {
            item {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        } else if (account.accountNumber.isEmpty()) {
            item {
                Text(
                    text = stringResource(id = R.string.home_account_not_found),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }
        } else {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(id = R.string.home_balance_label),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currencyFormat.format(account.balance),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                id = R.string.home_account_number,
                                account.accountNumber
                            ),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                BankButton(
                    text = stringResource(id = R.string.home_transfer_button),
                    onClick = onTransferClick
                )
            }

            item {
                BankButton(
                    text = stringResource(id = R.string.home_profile_button),
                    onClick = onProfileClick
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Text(
                    text = stringResource(id = R.string.home_transactions_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            when {
                isLoading -> item {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }

                hasError -> item {
                    Text(
                        text = stringResource(id = R.string.home_error),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp
                    )
                }

                transactions.isEmpty() -> item {
                    Text(
                        text = stringResource(id = R.string.home_no_transactions),
                        fontSize = 14.sp
                    )
                }

                else -> items(transactions) { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        myAccountNumber = account.accountNumber,
                        amountText = currencyFormat.format(transaction.amount),
                        dateText = dateFormat.format(transaction.timestamp)
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun TransactionItem(
    transaction: Transaction,
    myAccountNumber: String,
    amountText: String,
    dateText: String
) {
    val isOutgoing = transaction.originAccountNumber == myAccountNumber
    val description = if (isOutgoing) {
        stringResource(id = R.string.transaction_sent, transaction.destinationAccountNumber)
    } else {
        stringResource(id = R.string.transaction_received, transaction.originAccountNumber)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = description, fontSize = 14.sp)
            Text(text = dateText, fontSize = 12.sp)
        }
        Text(
            text = if (isOutgoing) "- $amountText" else "+ $amountText",
            fontWeight = FontWeight.Bold,
            color = if (isOutgoing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TestHomeView() {
    HomeContent(
        account = Account(
            accountNumber = "1114620024",
            ownerDocumentNumber = "1114620024",
            balance = 100000.0
        ),
        transactions = listOf(
            Transaction(
                id = "1",
                originAccountNumber = "BANCO",
                destinationAccountNumber = "1114620024",
                amount = 500000.0,
                timestamp = 1732200000000L
            )
        ),
        isLoading = false,
        hasError = false,
        onTransferClick = {},
        onProfileClick = {}
    )
}

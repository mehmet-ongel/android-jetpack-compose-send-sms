package com.oakacademy.sendsms

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.oakacademy.sendsms.ui.theme.SendSmsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SendSmsTheme {
                MainScreen(this)
            }
        }
    }
}

@Composable
fun MainScreen(context: ComponentActivity){

    var message by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var snackBarHostState = remember { SnackbarHostState() }
    var coroutineScope = rememberCoroutineScope()
    var snackBarResult by remember { mutableStateOf<SnackbarResult?>(null) }


    //register
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { permissionResult ->

        if (permissionResult){
            sendSMS(context,message,phoneNumber)
        }else{
            //if user denies permission
            coroutineScope.launch {

                snackBarResult = snackBarHostState.showSnackbar(
                    message = "To send an SMS, you should allow the permission.",
                    actionLabel = "Allow",
                    withDismissAction = true,
                    duration = SnackbarDuration.Indefinite
                )

            }
        }

    }

    LaunchedEffect(snackBarResult) {

        snackBarResult?.let { result ->

            if (result == SnackbarResult.ActionPerformed){
                smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
            }

        }

    }



    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState
            )
        }
    ) {contentPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = message,
                onValueChange = {message = it},
                label = {Text("Message")},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp)
                    .height(150.dp)
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {phoneNumber = it},
                label = {Text("Phone number")},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (message.isNotEmpty() && phoneNumber.isNotEmpty()){
                        checkAndRequestPermission(context,message,phoneNumber,smsPermissionLauncher)
                    }else{
                        Toast.makeText(context,"Fill in all the fields.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp)
                    .height(60.dp)
            ) {

                Text("Send SMS", fontSize = 18.sp)

            }

        }
    }

}

private fun sendSMS(
    context : ComponentActivity,
    message : String,
    phoneNumber : String){

    val smsManager : SmsManager = if (Build.VERSION.SDK_INT >= 23){
         context.getSystemService(SmsManager::class.java)
    }else{
        SmsManager.getDefault()
    }

    smsManager.sendTextMessage(phoneNumber,null,message,null,null)

    Toast.makeText(context,"Message sent.", Toast.LENGTH_SHORT).show()

}

private fun checkAndRequestPermission(
    context : ComponentActivity,
    message: String,
    phoneNumber: String,
    permissionLauncher : ActivityResultLauncher<String>
){

    if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)){
        //ask for permission

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED){

            sendSMS(context,message,phoneNumber)

        }else{

            permissionLauncher.launch(Manifest.permission.SEND_SMS)

        }

    }else{
        Toast.makeText(context,"Please use a device with SMS capability to send messages", Toast.LENGTH_SHORT).show()
    }

}















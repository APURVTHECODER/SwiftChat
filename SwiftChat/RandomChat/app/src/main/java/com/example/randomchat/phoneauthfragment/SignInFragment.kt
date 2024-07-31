package com.example.randomchat.phoneauthfragment

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.randomchat.R
import com.example.randomchat.Utils
import com.example.randomchat.databinding.FragmentSignInBinding
import com.example.randomchat.viewmodel.AuthPhone


class SignInFragment : Fragment() {
    private lateinit var binding: FragmentSignInBinding
    private val viewModel : AuthPhone by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSignInBinding.inflate(layoutInflater)
        onContinueButtonClick()
        getUserNumber()
        setStatusBarColor()
        return binding.root
    }
    private fun onContinueButtonClick(){
        binding.btnContinue.setOnClickListener{
            val number = binding.etUserNumber.text.toString()
            if(number.isEmpty() || number.length!=10){
                Utils.showToast(requireContext(), "Please enter valid phone number")
            }
            else{

                // While Bundle can be included as extras within an Intent, they are separate
                // concepts with distinct purposes. Intent handles communication and triggering
                // actions, while Bundle handles data storage and passing within the application.


            }
        }
    }
    private fun getUserNumber() {
        binding.etUserNumber.addTextChangedListener( object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(number: CharSequence?, p1: Int, p2: Int, p3: Int) {
                val len = number?.length
                if (len == 10) {
                    binding.btnContinue.setBackgroundColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.pink
                        )
                    )
                    val bundle = Bundle()
                    bundle.putString("number",number.toString())
                    findNavController().navigate(R.id.action_signInFragment_to_OTPFragment2, bundle)
                } else {
                    binding.btnContinue.setBackgroundColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.black
                        )
                    )
                }
            }

            override fun afterTextChanged(p0: Editable?) {

            }
        })
    }
    private fun setStatusBarColor(){
        activity?.window?.apply {
            val statusBarColors = ContextCompat.getColor(requireContext(), R.color.pink)
            statusBarColor = statusBarColors
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }


}
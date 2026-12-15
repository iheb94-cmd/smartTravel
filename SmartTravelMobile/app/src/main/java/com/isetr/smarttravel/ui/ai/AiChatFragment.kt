
package com.isetr.smarttravel.ui.ai

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.isetr.smarttravel.R
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle

import com.isetr.smarttravel.data.model.AiRecommendationRequest
import com.isetr.smarttravel.data.model.AiRecommendationResponse

import kotlinx.coroutines.launch

class AiChatFragment : Fragment() {

    private lateinit var viewModel: AiChatViewModel
    private lateinit var recommendationViewModel: AiRecommendationViewModel

    private lateinit var messagesContainer: LinearLayout
    private lateinit var scrollView: ScrollView
    private lateinit var inputMessage: EditText
    private lateinit var sendButton: Button
    private lateinit var loadingBar: ProgressBar
    private lateinit var errorText: TextView

    private var currentRecommendations =
        emptyList<AiRecommendationResponse>()

    private var hasSearchedRecommendations = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: android.os.Bundle?
    ): View {

        viewModel =
            ViewModelProvider(this)[AiChatViewModel::class.java]

        recommendationViewModel =
            ViewModelProvider(this)[AiRecommendationViewModel::class.java]

        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(245, 247, 251))
            setPadding(16.dp(), 12.dp(), 16.dp(), 12.dp())
        }

        // HEADER
        val header = TextView(requireContext()).apply {
            text = "✈ SmartTravel Assistant"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(30, 64, 110))
            gravity = Gravity.CENTER
            setPadding(8.dp(), 16.dp(), 8.dp(), 8.dp())
        }

        val subtitle = TextView(requireContext()).apply {
            text = "Votre assistant intelligent de voyage"
            textSize = 13f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(8.dp(), 0, 8.dp(), 16.dp())
        }

        root.addView(header)
        root.addView(subtitle)

        // BOUTON RECOMMANDATIONS
        val recommendationButton = Button(requireContext()).apply {
            text = "✨ Trouver mon voyage"
            textSize = 14f
            setTextColor(Color.WHITE)
            background = roundedBackground(
                Color.rgb(30, 100, 180),
                16
            )
        }

        root.addView(
            recommendationButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                50.dp()
            ).apply {
                setMargins(0, 4.dp(), 0, 10.dp())
            }
        )

        recommendationButton.setOnClickListener {
            showRecommendationDialog()
        }

        // ZONE DE CONVERSATION
        scrollView = ScrollView(requireContext()).apply {
            isFillViewport = true
        }

        messagesContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4.dp(), 8.dp(), 4.dp(), 8.dp())
        }

        scrollView.addView(
            messagesContainer,
            android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // INDICATEUR DE CHARGEMENT
        loadingBar = ProgressBar(requireContext()).apply {
            visibility = View.GONE
        }

        root.addView(
            loadingBar,
            LinearLayout.LayoutParams(
                32.dp(),
                32.dp()
            ).apply {
                gravity = Gravity.CENTER
            }
        )

        // MESSAGE D'ERREUR
        errorText = TextView(requireContext()).apply {
            textSize = 12f
            setTextColor(Color.RED)
            visibility = View.GONE
            setPadding(4.dp(), 4.dp(), 4.dp(), 4.dp())
        }

        root.addView(errorText)

        // ZONE DE SAISIE
        val bottomLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 8.dp(), 0, 4.dp())
        }

        inputMessage = EditText(requireContext()).apply {
            hint = "Posez votre question..."
            textSize = 14f
            maxLines = 3
            setPadding(12.dp(), 8.dp(), 12.dp(), 8.dp())
            background = roundedBackground(Color.WHITE, 20)
        }

        bottomLayout.addView(
            inputMessage,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        sendButton = Button(requireContext()).apply {
            text = "Envoyer"
            textSize = 12f
        }

        bottomLayout.addView(
            sendButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                48.dp()
            ).apply {
                marginStart = 6.dp()
            }
        )

        root.addView(bottomLayout)

        // ACTION ENVOYER
        sendButton.setOnClickListener {

            val message = inputMessage.text.toString().trim()

            if (message.isNotEmpty()) {
                viewModel.sendMessage(message)
                inputMessage.text.clear()
            }
        }

        observeViewModels()

        return root
    }

    // OBSERVER LES DEUX VIEWMODELS
    private fun observeViewModels() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                launch {
                    viewModel.uiState.collect { state ->

                        displayMessages(state.messages)

                        if (state.error != null) {
                            errorText.text = state.error
                            errorText.visibility = View.VISIBLE
                        }

                        sendButton.isEnabled = !state.isLoading
                    }
                }

                launch {
                    recommendationViewModel.uiState.collect { state ->

                        if (state.isLoading) {
                            hasSearchedRecommendations = false
                            loadingBar.visibility = View.VISIBLE
                            errorText.visibility = View.GONE
                        } else {
                            loadingBar.visibility = View.GONE

                            if (state.error != null) {
                                errorText.text = state.error
                                errorText.visibility = View.VISIBLE
                            } else {
                                errorText.visibility = View.GONE
                            }

                            hasSearchedRecommendations = true
                        }

                        currentRecommendations = state.recommendations

                        displayMessages(
                            viewModel.uiState.value.messages
                        )
                    }
                }
            }
        }
    }

    // AFFICHER LES MESSAGES
    private fun displayMessages(messages: List<ChatMessage>) {

        messagesContainer.removeAllViews()

        if (messages.isEmpty()) {

            val welcome = TextView(requireContext()).apply {
                text = "Bonjour ! 👋\n\n" +
                        "Je suis SmartTravel Assistant. " +
                        "Je peux vous aider à découvrir des destinations, " +
                        "préparer vos voyages et organiser vos journées.\n\n" +
                        "Comment puis-je vous aider ?"

                textSize = 16f
                setTextColor(Color.DKGRAY)
                setPadding(16.dp(), 16.dp(), 16.dp(), 16.dp())
                background = roundedBackground(Color.WHITE, 18)
            }

            messagesContainer.addView(
                welcome,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(4.dp(), 8.dp(), 50.dp(), 12.dp())
                }
            )
        }

        messages.forEach { message ->

            val bubble = TextView(requireContext()).apply {

                text = message.text
                textSize = 15f

                setTextColor(
                    if (message.isUser) Color.WHITE
                    else Color.rgb(40, 45, 55)
                )

                setPadding(14.dp(), 12.dp(), 14.dp(), 12.dp())

                background = roundedBackground(
                    if (message.isUser)
                        Color.rgb(37, 99, 180)
                    else Color.WHITE,
                    18
                )
            }

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {

                setMargins(
                    if (message.isUser) 45.dp() else 4.dp(),
                    5.dp(),
                    if (message.isUser) 4.dp() else 45.dp(),
                    5.dp()
                )

                gravity = if (message.isUser)
                    Gravity.END
                else
                    Gravity.START
            }

            messagesContainer.addView(bubble, params)
        }

        // AFFICHER LES RECOMMANDATIONS APRÈS LES MESSAGES
        if (hasSearchedRecommendations) {
            displayRecommendationCards()
        }

        scrollView.post {
            scrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    // FORMULAIRE DES PRÉFÉRENCES
    private fun showRecommendationDialog() {

        val form = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp(), 8.dp(), 24.dp(), 8.dp())
        }

        val destinationInput = EditText(requireContext()).apply {
            hint = "Destination (ex : Turquie)"
            isSingleLine = true
        }

        val budgetInput = EditText(requireContext()).apply {
            hint = "Budget maximum (DT)"
            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        val typeInput = EditText(requireContext()).apply {
            hint = "Type de circuit (ex : Culturel)"
            isSingleLine = true
        }

        val travelersInput = EditText(requireContext()).apply {
            hint = "Nombre de voyageurs"
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        form.addView(destinationInput)
        form.addView(budgetInput)
        form.addView(typeInput)
        form.addView(travelersInput)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("✨ Trouvons votre voyage")
            .setMessage("Indiquez vos préférences.")
            .setView(form)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Rechercher", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val destination =
                        destinationInput.text.toString().trim()

                    val budget =
                        budgetInput.text.toString()
                            .trim()
                            .toDoubleOrNull()

                    val type =
                        typeInput.text.toString().trim()

                    val travelers =
                        travelersInput.text.toString()
                            .trim()
                            .toIntOrNull()

                    if (
                        destination.isEmpty() ||
                        budget == null ||
                        budget <= 0 ||
                        type.isEmpty() ||
                        travelers == null ||
                        travelers <= 0
                    ) {
                        Toast.makeText(
                            requireContext(),
                            "Veuillez remplir correctement tous les champs.",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@setOnClickListener
                    }

                    val request = AiRecommendationRequest(
                        budgetMax = budget,
                        destination = destination,
                        typeCircuit = type,
                        nombreVoyageurs = travelers
                    )

                    hasSearchedRecommendations = false
                    currentRecommendations = emptyList()

                    recommendationViewModel.getRecommendations(request)

                    dialog.dismiss()
                }
        }

        dialog.show()
    }

    // AFFICHER LES CARTES DE RECOMMANDATIONS
    private fun displayRecommendationCards() {

        if (currentRecommendations.isEmpty()) {

            val emptyMessage = TextView(requireContext()).apply {
                text = "😕 Aucune offre ne correspond à vos préférences. " +
                        "Essayez avec un autre budget ou une autre destination."

                textSize = 14f
                setTextColor(Color.DKGRAY)
                setPadding(12.dp(), 16.dp(), 12.dp(), 16.dp())
                background = roundedBackground(Color.WHITE, 16)
            }

            messagesContainer.addView(
                emptyMessage,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(4.dp(), 8.dp(), 4.dp(), 12.dp())
                }
            )

            return
        }

        val title = TextView(requireContext()).apply {
            text = "✨ Voici les voyages recommandés pour vous"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(30, 64, 110))
            setPadding(8.dp(), 16.dp(), 8.dp(), 12.dp())
        }

        messagesContainer.addView(title)

        currentRecommendations.forEach { offer ->

            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16.dp(), 14.dp(), 16.dp(), 14.dp())
                background = roundedBackground(Color.WHITE, 18)
                elevation = 3.dp().toFloat()
            }

            fun addLine(text: String, bold: Boolean = false) {

                val line = TextView(requireContext()).apply {
                    this.text = text
                    textSize = 14f
                    setTextColor(Color.rgb(45, 55, 70))
                    setPadding(0, 4.dp(), 0, 4.dp())

                    if (bold) {
                        setTypeface(null, Typeface.BOLD)
                    }
                }

                card.addView(line)
            }

            addLine(offer.nomOffre, true)
            addLine("✈ Vol : ${offer.nomVol ?: "Non précisé"}")
            addLine("🏨 Hôtel : ${offer.nomHotel ?: "Non précisé"}")
            addLine("🗺 Circuit : ${offer.nomCircuit ?: "Non précisé"}")
            addLine("📍 Destination : ${offer.destination ?: "Non précisée"}")
            addLine("📅 Du ${offer.dateDebut ?: "?"} au ${offer.dateFin ?: "?"}")
            addLine("💰 Prix : ${offer.prixTotal} DT", true)
            addLine("👥 Places disponibles : ${offer.nombrePlaces}")

            addLine(
                "🤖 Pourquoi cette offre ? ${offer.raisonRecommandation}"
            )

            val detailsButton = Button(requireContext()).apply {
                text = "Voir les détails"
                textSize = 13f
                setTextColor(Color.WHITE)
                background = roundedBackground(
                    Color.rgb(30, 100, 180),
                    14
                )
            }

            detailsButton.setOnClickListener {

                val bundle = android.os.Bundle().apply {
                    putInt("offreId", offer.idOffre.toInt())
                }

                androidx.navigation.fragment.NavHostFragment
                    .findNavController(this@AiChatFragment)
                    .navigate(
                        R.id.offerDetailsFragment,
                        bundle
                    )
            }

            card.addView(
                detailsButton,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    48.dp()
                ).apply {
                    topMargin = 10.dp()
                }
            )

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(4.dp(), 6.dp(), 4.dp(), 12.dp())
            }

            messagesContainer.addView(card, params)
        }
    }

    // FOND ARRONDI
    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.dp().toFloat()
        }
    }

    // CONVERSION DP
    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}

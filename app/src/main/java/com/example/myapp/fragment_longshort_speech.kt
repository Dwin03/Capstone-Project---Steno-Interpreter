package com.example.myapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Bitmap.Config
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder

class fragment_longshort_speech : Fragment(R.layout.desfrag_longshort_speech) {

    private lateinit var resultEditText: EditText
    private lateinit var recButton: ImageButton
    private lateinit var proceedButton: Button
    private lateinit var stenoImageView: ImageView  // Container for steno image
    private var speechRecognizer: SpeechRecognizer? = null
    private val recordedText = StringBuilder()
    private lateinit var tflite: Interpreter

    // Direct mapping from word (in lowercase) to asset image filename.
    // If the recognized word exists in this mapping, the corresponding image is loaded.
    private val directMapping: Map<String, String> = mapOf(
        "afraid" to "dataset/afraid/img1.png",
        "again" to "dataset/again/img1.png",
        "aim" to "dataset/aim/img1.png",
        "alarm" to "dataset/alarm/img1.png",
        "aid" to "dataset/aid/img1.png",
        "books" to "dataset/books/img1.png",
        "people" to "dataset/people/img1.png",
        "flame" to "dataset/flame/img1.png",
        "small" to "dataset/small/img1.png",
        "why" to "dataset/why/img1.png",
        "high" to "dataset/high/img1.png",
        "all" to "dataset/all/img1.png",
        "hope" to "dataset/hope/img1.png",
        "taming" to "dataset/taming/img1.png",
        "readers" to "dataset/readers/img1.png",
        "same" to "dataset/same/img1.png",
        "it will not" to "dataset/it will not/img1.png",
        "heading" to "dataset/heading/img1.png",
        "made" to "dataset/made/img1.png",
        "piece" to "dataset/piece/img1.png",
        "delay" to "dataset/delay/img1.png",
        "book" to "dataset/book/img1.png",
        "paper" to "dataset/paper/img1.png",
        "beds" to "dataset/beds/img1.png",
        "date" to "dataset/date/img1.png",
        "buy" to "dataset/buy/img1.png",
        "neighbor" to "dataset/neighbor/img1.png",
        "owning" to "dataset/owning/img1.png",
        "make" to "dataset/make/img1.png",
        "lean" to "dataset/lean/img1.png",
        "red" to "dataset/red/img1.png",
        "does" to "dataset/does/img1.png",
        "are in, are not" to "dataset/are in, are not/img1.png",
        "a, an" to "dataset/a, an/img1.png",
        "of our" to "dataset/of our/img1.png",
        "cook" to "dataset/cook/img1.png",
        "saved" to "dataset/saved/img1.png",
        "noting" to "dataset/noting/img1.png",
        "tie" to "dataset/tie/img1.png",
        "while" to "dataset/while/img1.png",
        "dying" to "dataset/dying/img1.png",
        "seem" to "dataset/seem/img1.png",
        "delight" to "dataset/delight/img1.png",
        "gleam" to "dataset/gleam/img1.png",
        "heart" to "dataset/heart/img1.png",
        "I will" to "dataset/I will/img1.png",
        "tried" to "dataset/tried/img1.png",
        "later" to "dataset/later/img1.png",
        "cake" to "dataset/cake/img1.png",
        "cookbook" to "dataset/cookbook/img1.png",
        "train" to "dataset/train/img1.png",
        "who" to "dataset/who/img1.png",
        "seat, set, sit" to "dataset/seat, set, sit/img1.png",
        "making" to "dataset/making/img1.png",
        "glow" to "dataset/glow/img1.png",
        "investing" to "dataset/investing/img1.png",
        "on" to "dataset/on/img1.png",
        "phone" to "dataset/phone/img1.png",
        "fly" to "dataset/fly/img1.png",
        "weeks" to "dataset/weeks/img1.png",
        "see" to "dataset/see/img1.png",
        "needs" to "dataset/needs/img1.png",
        "note" to "dataset/note/img1.png",
        "sweet" to "dataset/sweet/img1.png",
        "indeed" to "dataset/indeed/img1.png",
        "waste" to "dataset/waste/img1.png",
        "base" to "dataset/base/img1.png",
        "of" to "dataset/of/img1.png",
        "eat" to "dataset/eat/img1.png",
        "grade" to "dataset/grade/img1.png",
        "inviting" to "dataset/inviting/img1.png",
        "way" to "dataset/way/img1.png",
        "Fay" to "dataset/Fay/img1.png",
        "art" to "dataset/art/img1.png",
        "leader" to "dataset/leader/img1.png",
        "he" to "dataset/he/img1.png",
        "as" to "dataset/as/img1.png",
        ";" to "dataset/;/img1.png",
        "Dave" to "dataset/Dave/img1.png",
        "ate" to "dataset/ate/img1.png",
        "!" to "dataset/!/img1.png",
        "ray" to "dataset/ray/img1.png",
        "vase" to "dataset/vase/img1.png",
        "lie" to "dataset/lie/img1.png",
        "Dean" to "dataset/Dean/img1.png",
        "lighter" to "dataset/lighter/img1.png",
        "man" to "dataset/man/img1.png",
        "days" to "dataset/days/img1.png",
        "hitting" to "dataset/hitting/img1.png",
        "place" to "dataset/place/img1.png",
        "mate" to "dataset/mate/img1.png",
        "well, will" to "dataset/well, will/img1.png",
        "try" to "dataset/try/img1.png",
        "I am" to "dataset/I am/img1.png",
        "flown" to "dataset/flown/img1.png",
        "home" to "dataset/home/img1.png",
        "dear" to "dataset/dear/img1.png",
        "space" to "dataset/space/img1.png",
        "him" to "dataset/him/img1.png",
        "boat, bought" to "dataset/boat, bought/img1.png",
        "has" to "dataset/has/img1.png",
        "rain" to "dataset/rain/img1.png",
        "most" to "dataset/most/img1.png",
        "swell" to "dataset/swell/img1.png",
        "increase" to "dataset/increase/img1.png",
        "had" to "dataset/had/img1.png",
        "suit" to "dataset/suit/img1.png",
        "ran" to "dataset/ran/img1.png",
        "given" to "dataset/given/img1.png",
        "leads" to "dataset/leads/img1.png",
        "invite" to "dataset/invite/img1.png",
        "gave" to "dataset/gave/img1.png",
        "ride" to "dataset/ride/img1.png",
        "line" to "dataset/line/img1.png",
        "stay" to "dataset/stay/img1.png",
        "hire" to "dataset/hire/img1.png",
        "(" to "dataset/(/img1.png",
        "tied" to "dataset/tied/img1.png",
        "am" to "dataset/am/img1.png",
        "fruit" to "dataset/fruit/img1.png",
        "flew" to "dataset/flew/img1.png",
        "like" to "dataset/like/img1.png",
        "bright" to "dataset/bright/img1.png",
        "seems" to "dataset/seems/img1.png",
        "little" to "dataset/little/img1.png",
        "saw" to "dataset/saw/img1.png",
        "vote" to "dataset/vote/img1.png",
        "desk, disk" to "dataset/desk, disk/img1.png",
        "it" to "dataset/it/img1.png",
        "army" to "dataset/army/img1.png",
        "mean" to "dataset/mean/img1.png",
        "bay" to "dataset/bay/img1.png",
        "safes" to "dataset/safes/img1.png",
        "(colon)" to "dataset/(colon)/img1.png",
        "I would not" to "dataset/I would not/img1.png",
        "hammer" to "dataset/hammer/img1.png",
        "liked" to "dataset/liked/img1.png",
        "dash" to "dataset/dash/img1.png",
        "law" to "dataset/law/img1.png",
        "meter" to "dataset/meter/img1.png",
        "own" to "dataset/own/img1.png",
        "late" to "dataset/late/img1.png",
        "deed" to "dataset/deed/img1.png",
        "may" to "dataset/may/img1.png",
        "clean" to "dataset/clean/img1.png",
        "mode" to "dataset/mode/img1.png",
        "hit" to "dataset/hit/img1.png",
        "let" to "dataset/let/img1.png",
        "hate" to "dataset/hate/img1.png",
        "rate" to "dataset/rate/img1.png",
        "beats" to "dataset/beats/img1.png",
        "so" to "dataset/so/img1.png",
        "food" to "dataset/food/img1.png",
        "in, not" to "dataset/in, not/img1.png",
        "enough" to "dataset/enough/img1.png",
        "we" to "dataset/we/img1.png",
        "harm" to "dataset/harm/img1.png",
        "more" to "dataset/more/img1.png",
        "flying" to "dataset/flying/img1.png",
        "(question mark)" to "dataset/(question mark)/img1.png",
        "scene, seen" to "dataset/scene, seen/img1.png",
        "fame" to "dataset/fame/img1.png",
        "know, no" to "dataset/know, no/img1.png",
        "meat, meet" to "dataset/meat, meet/img1.png",
        "night" to "dataset/night/img1.png",
        "low" to "dataset/low/img1.png",
        "hot" to "dataset/hot/img1.png",
        "fee" to "dataset/fee/img1.png",
        "will not" to "dataset/will not/img1.png",
        "tame" to "dataset/tame/img1.png",
        "ladder" to "dataset/ladder/img1.png",
        "hurting" to "dataset/hurting/img1.png",
        "pull" to "dataset/pull/img1.png",
        "post" to "dataset/post/img1.png",
        "heat" to "dataset/heat/img1.png",
        "crate" to "dataset/crate/img1.png",
        "it will" to "dataset/it will/img1.png",
        "frame" to "dataset/frame/img1.png",
        "to, too, two" to "dataset/to, too, two/img1.png",
        "price, prize" to "dataset/price, prize/img1.png",
        "sales" to "dataset/sales/img1.png",
        "took" to "dataset/took/img1.png",
        "eager" to "dataset/eager/img1.png",
        "knit" to "dataset/knit/img1.png",
        "wait" to "dataset/wait/img1.png",
        "dad" to "dataset/dad/img1.png",
        "trailer" to "dataset/trailer/img1.png",
        "laugh" to "dataset/laugh/img1.png",
        "or" to "dataset/or/img1.png",
        "say" to "dataset/say/img1.png",
        "write" to "dataset/write/img1.png",
        "game" to "dataset/game/img1.png",
        "do" to "dataset/do/img1.png",
        "would" to "dataset/would/img1.png",
        "dating" to "dataset/dating/img1.png",
        "pay" to "dataset/pay/img1.png",
        "go" to "dataset/go/img1.png",
        "knee" to "dataset/knee/img1.png",
        "great" to "dataset/great/img1.png",
        "raised" to "dataset/raised/img1.png",
        "writes" to "dataset/writes/img1.png",
        "clearing" to "dataset/clearing/img1.png",
        "bed" to "dataset/bed/img1.png",
        "road" to "dataset/road/img1.png",
        "Tom" to "dataset/Tom/img1.png",
        "label" to "dataset/label/img1.png",
        "invest" to "dataset/invest/img1.png",
        "up" to "dataset/up/img1.png",
        "are, hour, our" to "dataset/are, hour, our/img1.png",
        "legal" to "dataset/legal/img1.png",
        "came" to "dataset/came/img1.png",
        "Paul" to "dataset/Paul/img1.png",
        "brief" to "dataset/brief/img1.png",
        "vain" to "dataset/vain/img1.png",
        "Army ()" to "dataset/Army ()/img1.png",
        "sue" to "dataset/sue/img1.png",
        "tow" to "dataset/tow/img1.png",
        "mine" to "dataset/mine/img1.png",
        "lot" to "dataset/lot/img1.png",
        "litter" to "dataset/litter/img1.png",
        "gain" to "dataset/gain/img1.png",
        "naming" to "dataset/naming/img1.png",
        "heating" to "dataset/heating/img1.png",
        "feed" to "dataset/feed/img1.png",
        "pipe" to "dataset/pipe/img1.png",
        "letting" to "dataset/letting/img1.png",
        "opens" to "dataset/opens/img1.png",
        "wrote" to "dataset/wrote/img1.png",
        "I would" to "dataset/I would/img1.png",
        "feet" to "dataset/feet/img1.png",
        "hat" to "dataset/hat/img1.png",
        "least, list" to "dataset/least, list/img1.png",
        "May ()" to "dataset/May ()/img1.png",
        "team" to "dataset/team/img1.png",
        "did" to "dataset/did/img1.png",
        "foot" to "dataset/foot/img1.png",
        "duty" to "dataset/duty/img1.png",
        "inside" to "dataset/inside/img1.png",
        "hurt" to "dataset/hurt/img1.png",
        "die, dye" to "dataset/die, dye/img1.png",
        "even" to "dataset/even/img1.png",
        "leasing" to "dataset/leasing/img1.png",
        "safe" to "dataset/safe/img1.png",
        "mailing" to "dataset/mailing/img1.png",
        "light" to "dataset/light/img1.png",
        "lane" to "dataset/lane/img1.png",
        "goal" to "dataset/goal/img1.png",
        "meeting" to "dataset/meeting/img1.png",
        "dough" to "dataset/dough/img1.png",
        "title" to "dataset/title/img1.png",
        "(hypen)" to "dataset/(hypen)/img1.png",
        "main" to "dataset/main/img1.png",
        "white" to "dataset/white/img1.png",
        "my" to "dataset/my/img1.png",
        "take" to "dataset/take/img1.png",
        "met" to "dataset/met/img1.png",
        "guide" to "dataset/guide/img1.png",
        "matter" to "dataset/matter/img1.png",
        "Amy" to "dataset/Amy/img1.png",
        "car, care" to "dataset/car, care/img1.png",
        "at, it" to "dataset/at, it/img1.png",
        "pass, pays" to "dataset/pass, pays/img1.png",
        "total" to "dataset/total/img1.png",
        "fry" to "dataset/fry/img1.png",
        "I" to "dataset/I/img1.png",
        "better" to "dataset/better/img1.png",
        "dealer" to "dataset/dealer/img1.png",
        "known" to "dataset/known/img1.png",
        "best" to "dataset/best/img1.png",
        "number" to "dataset/number/img1.png",
        "motor" to "dataset/motor/img1.png",
        "week" to "dataset/week/img1.png",
        "Steven" to "dataset/Steven/img1.png",
        "tea" to "dataset/tea/img1.png",
        "regret" to "dataset/regret/img1.png",
        "day" to "dataset/day/img1.png",
        "grain" to "dataset/grain/img1.png",
        "moved" to "dataset/moved/img1.png",
        "nice" to "dataset/nice/img1.png",
        "whom" to "dataset/whom/img1.png",
        "blame" to "dataset/blame/img1.png",
        "lay" to "dataset/lay/img1.png",
        "taught" to "dataset/taught/img1.png",
        "please" to "dataset/please/img1.png",
        "might" to "dataset/might/img1.png",
        "give" to "dataset/give/img1.png",
        "us" to "dataset/us/img1.png",
        "put" to "dataset/put/img1.png",
        "raid" to "dataset/raid/img1.png",
        "green" to "dataset/green/img1.png",
        "arm" to "dataset/arm/img1.png",
        "name" to "dataset/name/img1.png",
        "move" to "dataset/move/img1.png",
        ")" to "dataset/)/img1.png",
        "faced, fast" to "dataset/faced, fast/img1.png",
        "despite" to "dataset/despite/img1.png",
        "face" to "dataset/face/img1.png",
        "," to "dataset/,/img1.png",
        "me" to "dataset/me/img1.png",
        "net" to "dataset/net/img1.png",
        "tone" to "dataset/tone/img1.png",
        "save" to "dataset/save/img1.png",
        "names" to "dataset/names/img1.png",
        "must" to "dataset/must/img1.png",
        "room" to "dataset/room/img1.png",
        "I will not" to "dataset/I will not/img1.png",
        "cite, sight, site" to "dataset/cite, sight, site/img1.png",
        "sign" to "dataset/sign/img1.png",
        "leading" to "dataset/leading/img1.png",
        "beat" to "dataset/beat/img1.png",
        "reader" to "dataset/reader/img1.png",
        "knew, new" to "dataset/knew, new/img1.png",
        "led" to "dataset/led/img1.png",
        "noon" to "dataset/noon/img1.png",
        "Sue ()" to "dataset/Sue ()/img1.png",
        "near" to "dataset/near/img1.png",
        "free" to "dataset/free/img1.png",
        "row" to "dataset/row/img1.png",
        "based" to "dataset/based/img1.png",
        "trade" to "dataset/trade/img1.png",
        "if" to "dataset/if/img1.png",
        "her" to "dataset/her/img1.png",
        "big" to "dataset/big/img1.png",
        "Navy" to "dataset/Navy/img1.png",
        "heeding" to "dataset/heeding/img1.png"
    )

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views.
        resultEditText = view.findViewById(R.id.result)
        recButton = view.findViewById(R.id.recBtn)
        proceedButton = view.findViewById(R.id.proceedBtn)
        stenoImageView = view.findViewById(R.id.stenoImageView)

        // Load the TFLite model.
        try {
            loadTFLiteModel()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Failed to load model: ${e.message}", Toast.LENGTH_LONG).show()
            return
        }

        requestAudioPermissions()

        // Set up the speech recognition button (press to record).
        recButton.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    recordedText.clear()
                    startListening()
                    recButton.setColorFilter(ContextCompat.getColor(requireContext(), R.color.orange))
                }
                MotionEvent.ACTION_UP -> {
                    stopListening()
                    recButton.clearColorFilter()
                }
            }
            true
        }

        // When the user clicks "proceed", use the recorded text for steno conversion.
        proceedButton.setOnClickListener {
            val word = recordedText.toString().trim().lowercase()
            if (word.isNotBlank()) {
                resultEditText.setText(word)
                displayShorthandImage(word)
            } else {
                Toast.makeText(requireContext(), "No word recorded, please try again!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Initialize and set up the speech recognizer.
    private fun initializeSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext())
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                val errorMessage = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No match found. Please try again!"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service is busy"
                    SpeechRecognizer.ERROR_SERVER -> "Server error"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected"
                    else -> "Unknown error"
                }
                Toast.makeText(requireContext(), "Error recognizing speech: $errorMessage", Toast.LENGTH_SHORT).show()
            }

            override fun onResults(results: Bundle) {
                val matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    recordedText.clear()
                    recordedText.append(matches[0])
                } else {
                    Toast.makeText(requireContext(), "No speech recognized, try again!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partialMatches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!partialMatches.isNullOrEmpty()) {
                    recordedText.clear()
                    recordedText.append(partialMatches[0])
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startListening() {
        if (speechRecognizer == null) {
            initializeSpeechRecognizer()
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
        }
        speechRecognizer?.startListening(intent)
    }

    private fun stopListening() {
        speechRecognizer?.stopListening()
    }

    // Request audio recording permission if not already granted.
    private fun requestAudioPermissions() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        } else {
            initializeSpeechRecognizer()
        }
    }

    // Load the TFLite model from the assets folder.
    private fun loadTFLiteModel() {
        try {
            val model = FileUtil.loadMappedFile(requireContext(), "gregg_shorthand_classifier.tflite")
            tflite = Interpreter(model)
        } catch (e: Exception) {
            throw RuntimeException("Failed to load TFLite model", e)
        }
    }

    /**
     * Converts the provided text into a bitmap.
     * Adjust text size, typeface, or layout as needed.
     */
    private fun textToImage(text: String, width: Int, height: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = (height / 3).toFloat()
        }
        // Fill the canvas with a white background.
        canvas.drawColor(Color.WHITE)
        // Center the text on the canvas.
        val xPos = (canvas.width / 2 - paint.measureText(text) / 2)
        val yPos = (canvas.height / 2 - (paint.descent() + paint.ascent()) / 2)
        canvas.drawText(text, xPos, yPos, paint)
        return bitmap
    }

    /**
     * Converts a bitmap (assumed ARGB_8888) into a normalized ByteBuffer.
     * Normalizes pixel values to the range [0,1] as required by the model.
     */
    private fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val inputShape = tflite.getInputTensor(0).shape()  // e.g., [1, height, width, 3]
        val height = inputShape[1]
        val width = inputShape[2]
        val channels = inputShape[3]
        val byteBuffer = ByteBuffer.allocateDirect(width * height * channels * 4)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(width * height)
        bitmap.getPixels(intValues, 0, width, 0, 0, width, height)
        for (pixel in intValues) {
            val r = ((pixel shr 16) and 0xFF) / 255.0f
            val g = ((pixel shr 8) and 0xFF) / 255.0f
            val b = (pixel and 0xFF) / 255.0f
            byteBuffer.putFloat(r)
            byteBuffer.putFloat(g)
            byteBuffer.putFloat(b)
        }
        byteBuffer.rewind()
        return byteBuffer
    }

    /**
     * Loads an image from the assets folder given its filename.
     */
    private fun loadImageFromAssets(filename: String): Bitmap? {
        return try {
            requireContext().assets.open(filename).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Failed to load asset image: $filename", Toast.LENGTH_SHORT).show()
            null
        }
    }

    /**
     * Converts the provided text into steno output.
     * If the text exists in the direct mapping, the corresponding image is loaded.
     * Otherwise, the text is rendered as an image, processed by the TFLite model, and the
     * output image is displayed in the container.
     */
    private fun displayShorthandImage(word: String) {
        if (!::tflite.isInitialized) {
            Toast.makeText(requireContext(), "Model not loaded, please try again!", Toast.LENGTH_SHORT).show()
            return
        }

        // Check for direct mapping.
        if (directMapping.containsKey(word)) {
            
            val assetName = directMapping[word]!!
            val bitmap = loadImageFromAssets(assetName)
            if (bitmap != null) {
                stenoImageView.setImageBitmap(bitmap)
            }
            return
        }

        try {
            // Get the model's expected input shape.
            val inputShape = tflite.getInputTensor(0).shape()  // Expected: [1, height, width, 3]
            val height = inputShape[1]
            val width = inputShape[2]
            // Render the text as an image.
            val inputBitmap = textToImage(word, width, height)
            val inputBuffer = bitmapToByteBuffer(inputBitmap)

            // Prepare an output buffer based on the model's output shape.
            val outputShape = tflite.getOutputTensor(0).shape()  // e.g., [1, outHeight, outWidth, 3]
            val outHeight = outputShape[1]
            val outWidth = outputShape[2]
            val outChannels = outputShape[3]
            val outputBuffer = ByteBuffer.allocateDirect(outHeight * outWidth * outChannels * 4)
            outputBuffer.order(ByteOrder.nativeOrder())

            // Run inference.
            tflite.run(inputBuffer, outputBuffer)
            outputBuffer.rewind()

            // Convert the output buffer to a Bitmap.
            val outputBitmap = byteBufferToBitmap(outputBuffer, outWidth, outHeight)
            // Display the output image.
            stenoImageView.setImageBitmap(outputBitmap)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error processing word: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    /**
     * Converts a ByteBuffer into a Bitmap.
     * Assumes the ByteBuffer contains normalized float values in the range [0,1]
     * for an image of dimensions (width x height) with 3 channels.
     */
    private fun byteBufferToBitmap(buffer: ByteBuffer, width: Int, height: Int): Bitmap {
        buffer.rewind()
        val bitmap = Bitmap.createBitmap(width, height, Config.ARGB_8888)
        val pixels = IntArray(width * height)
        for (i in 0 until width * height) {
            // Read float values for R, G, B.
            val r = (buffer.float * 255.0f).toInt().coerceIn(0, 255)
            val g = (buffer.float * 255.0f).toInt().coerceIn(0, 255)
            val b = (buffer.float * 255.0f).toInt().coerceIn(0, 255)
            pixels[i] = Color.argb(255, r, g, b)
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return bitmap
    }

    override fun onDestroyView() {
        super.onDestroyView()
        speechRecognizer?.destroy()
        tflite.close()
    }
}

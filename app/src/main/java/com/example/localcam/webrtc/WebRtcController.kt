package com.example.localcam.webrtc


​import android.content.Context


import android.graphics.Bitmap


import android.util.Log


import com.example.localcam.utils.MediaSaver


import kotlinx.coroutines.CoroutineScope


import kotlinx.coroutines.Dispatchers


import kotlinx.coroutines.launch


import kotlinx.coroutines.withContext


import org.json.JSONObject


import org.webrtc.*


import java.io.File


​class WebRtcController(


private val context: Context,


private val isCameraRole: Boolean,


private val onSendSignalingMessage: (JSONObject) -> Unit,


private val onConnectionStateChanged: (String) -> Unit


) {


val eglBase: EglBase = EglBase.create()


private var peerConnectionFactory: PeerConnectionFactory? = null


private var peerConnection: PeerConnection? = null


​private var videoCapturer: CameraVideoCapturer? = null


private var surfaceTextureHelper: SurfaceTextureHelper? = null


private var localVideoTrack: VideoTrack? = null


​private var remoteVideoTrack: VideoTrack? = null


private var remoteRenderer: SurfaceViewRenderer? = null


private var videoFileRenderer: VideoFileRenderer? = null


private var currentTempVideoFile: File? = null


var isRecordingVideo: Boolean = false


private set


​init {


initPeerConnectionFactory()


createPeerConnection()


}


​private fun initPeerConnectionFactory() {


val options = PeerConnectionFactory.InitializationOptions.builder(context)


.setEnableInternalTracer(false)


.createInitializationOptions()


PeerConnectionFactory.initialize(options)


​val encoderFactory = DefaultVideoEncoderFactory(


eglBase.eglBaseContext,


true,


true


)


val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)


​peerConnectionFactory = PeerConnectionFactory.builder()


.setVideoEncoderFactory(encoderFactory)


.setVideoDecoderFactory(decoderFactory)


.createPeerConnectionFactory()


}


​private fun createPeerConnection() {


val rtcConfig = PeerConnection.RTCConfiguration(emptyList()).apply {


sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN


continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY


}


​peerConnection = peerConnectionFactory?.createPeerConnection(rtcConfig, object : PeerConnection.Observer {


override fun onIceCandidate(candidate: IceCandidate) {


val json = JSONObject().apply {


put("type", "ice")


put("sdpMid", candidate.sdpMid)


put("sdpMLineIndex", candidate.sdpMLineIndex)


put("candidate", candidate.sdp)


}


onSendSignalingMessage(json)


}


​override fun onIceConnectionChange(newState: PeerConnection.IceConnectionState) {


Log.d("WebRtcController", "ICE State: $newState")


when (newState) {


PeerConnection.IceConnectionState.CONNECTED -> onConnectionStateChanged("Подключено (Прямой эфир)")


PeerConnection.IceConnectionState.DISCONNECTED -> onConnectionStateChanged("Соединение прервано")


PeerConnection.IceConnectionState.FAILED -> onConnectionStateChanged("Ошибка P2P соединения")


else -> {}


}


}


​override fun onTrack(transceiver: RtpTransceiver?) {


val track = transceiver?.receiver?.track()


if (track is VideoTrack) {


remoteVideoTrack = track


remoteRenderer?.let { renderer ->


track.addSink(renderer)


}


}


}


​override fun onSignalingChange(p0: PeerConnection.SignalingState?) {}


override fun onIceConnectionReceivingChange(p0: Boolean) {}


override fun onIceGatheringChange(p0: PeerConnection.IceGatheringState?) {}


override fun onIceCandidatesRemoved(p0: Array<out IceCandidate>?) {}


override fun onAddStream(p0: MediaStream?) {}


override fun onRemoveStream(p0: MediaStream?) {}


override fun onDataChannel(p0: DataChannel?) {}


override fun onRenegotiationNeeded() {}


})


}


​fun startCameraCapture(localRenderer: SurfaceViewRenderer) {


if (!isCameraRole) return


​localRenderer.init(eglBase.eglBaseContext, null)


localRenderer.setMirror(false)


localRenderer.setEnableHardwareScaler(true)


​val enumerator = Camera2Enumerator(context)


val deviceNames = enumerator.deviceNames


val backCamera = deviceNames.firstOrNull { enumerator.isBackFacing(it) } ?: deviceNames.firstOrNull()


​if (backCamera != null) {


videoCapturer = enumerator.createCapturer(backCamera, null)


surfaceTextureHelper = SurfaceTextureHelper.create("CaptureThread", eglBase.eglBaseContext)


val videoSource = peerConnectionFactory?.createVideoSource(videoCapturer!!.isScreencast)


​videoCapturer?.initialize(surfaceTextureHelper, context, videoSource?.capturerObserver)


videoCapturer?.startCapture(1280, 720, 30)


​localVideoTrack = peerConnectionFactory?.createVideoTrack("LOCAL_VIDEO_TRACK", videoSource)


localVideoTrack?.addSink(localRenderer)


​peerConnection?.addTrack(localVideoTrack, listOf("LOCAL_STREAM"))


}


}


​fun switchCamera() {


videoCapturer?.switchCamera(null)


}


​fun attachRemoteRenderer(renderer: SurfaceViewRenderer) {


remoteRenderer = renderer


renderer.init(eglBase.eglBaseContext, null)


renderer.setMirror(false)


renderer.setEnableHardwareScaler(true)


remoteVideoTrack?.addSink(renderer)


}


​fun createOffer() {


val constraints = MediaConstraints().apply {


mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"))


mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "false"))


}


​peerConnection?.createOffer(object : SdpObserver {


override fun onCreateSuccess(sdp: SessionDescription) {


peerConnection?.setLocalDescription(this, sdp)


val json = JSONObject().apply {


put("type", "offer")


put("sdp", sdp.description)


}


onSendSignalingMessage(json)


}


override fun onSetSuccess() {}


override fun onCreateFailure(err: String?) { Log.e("WebRTC", "Offer error: $err") }


override fun onSetFailure(err: String?) {}


}, constraints)


}


​fun handleOfferAndCreateAnswer(offerSdp: String) {


val sessionDescription = SessionDescription(SessionDescription.Type.OFFER, offerSdp)


peerConnection?.setRemoteDescription(object : SdpObserver {


override fun onSetSuccess() {


val constraints = MediaConstraints().apply {


mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))


mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "false"))


}


peerConnection?.createAnswer(object : SdpObserver {


override fun onCreateSuccess(answerSdp: SessionDescription) {


peerConnection?.setLocalDescription(this, answerSdp)


val json = JSONObject().apply {


put("type", "answer")


put("sdp", answerSdp.description)


}


onSendSignalingMessage(json)


}


override fun onSetSuccess() {}


override fun onCreateFailure(err: String?) {}


override fun onSetFailure(err: String?) {}


}, constraints)


}


override fun onCreateSuccess(p0: SessionDescription?) {}


override fun onCreateFailure(p0: String?) {}


override fun onSetFailure(p0: String?) {}


}, sessionDescription)


}


​fun handleAnswer(answerSdp: String) {


val sessionDescription = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)


peerConnection?.setRemoteDescription(object : SdpObserver {


override fun onSetSuccess() {}


override fun onCreateSuccess(p0: SessionDescription?) {}


override fun onCreateFailure(p0: String?) {}


override fun onSetFailure(p0: String?) {}


}, sessionDescription)


}


​fun addIceCandidate(sdpMid: String, sdpMLineIndex: Int, candidate: String) {


peerConnection?.addIceCandidate(IceCandidate(sdpMid, sdpMLineIndex, candidate))


}


​fun takePhoto(onResult: (Boolean) -> Unit) {


val renderer = remoteRenderer


if (renderer == null) {


onResult(false)


return


}


​renderer.addFrameListener(object : EglRenderer.FrameListener {


override fun onFrame(bitmap: Bitmap) {


renderer.removeFrameListener(this)


CoroutineScope(Dispatchers.IO).launch {


val saved = MediaSaver.savePhotoToGallery(context, bitmap)


withContext(Dispatchers.Main) {


onResult(saved)


}


}


}


}, 1.0f)


}


​fun startVideoRecording(): Boolean {


val track = remoteVideoTrack ?: return false


if (isRecordingVideo) return false


​return try {


val tempFile = File(context.cacheDir, "temp_record_${System.currentTimeMillis()}.mp4")


currentTempVideoFile = tempFile


videoFileRenderer = VideoFileRenderer(


tempFile.absolutePath,


eglBase.eglBaseContext,


false


)


track.addSink(videoFileRenderer)


isRecordingVideo = true


true


} catch (e: Exception) {


e.printStackTrace()


false


}


}


​fun stopVideoRecording(onSaved: (Boolean) -> Unit) {


if (!isRecordingVideo) {


onSaved(false)


return


}


​try {


videoFileRenderer?.let { fileRenderer ->


remoteVideoTrack?.removeSink(fileRenderer)


fileRenderer.release()


}


videoFileRenderer = null


isRecordingVideo = false


​val fileToSave = currentTempVideoFile


if (fileToSave != null) {


CoroutineScope(Dispatchers.IO).launch {


val success = MediaSaver.saveVideoFileToGallery(context, fileToSave)


withContext(Dispatchers.Main) {


onSaved(success)


}


}


} else {


onSaved(false)


}


} catch (e: Exception) {


e.printStackTrace()


isRecordingVideo = false


onSaved(false)


}


}


​fun release() {


try {


if (isRecordingVideo) {


videoFileRenderer?.release()


}


videoCapturer?.stopCapture()


videoCapturer?.dispose()


surfaceTextureHelper?.dispose()


peerConnection?.close()


peerConnection?.dispose()


peerConnectionFactory?.dispose()


eglBase.release()


} catch (e: Exception) {


e.printStackTrace()


}


}


}



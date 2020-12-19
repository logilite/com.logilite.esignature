/*
 * Design signature board for work with ZK
 *  
 * @author: Prakash Dudhat (prakashdudhat1@gmail.com)
 * 
 * @reference: https://github.com/szimek/signature_pad
 */
function SignatureApp() {

	this.initSignaturePad = initSignaturePad;

	// create a Signature Pad
	function initSignaturePad(imgID, parentID, currFormID, resetBtnID,
			saveBtnID, cancelBtnID) {
		if(IsSigWebInstalled()){
			topazSignatureApp.initTopazSignaturePad(imgID, parentID, currFormID, resetBtnID,
					saveBtnID, cancelBtnID);
		}
		else{
			drawingSignatureApp.initDrawingSignaturePad(imgID, parentID, currFormID, resetBtnID,
					saveBtnID, cancelBtnID);
		}
	}
}

var signatureApp = new SignatureApp();

window.onunload = window.onbeforeunload = (function() {
	closingSigWeb()
})

function closingSigWeb() {
	ClearTablet();
	SetTabletState(0, tmr);
}

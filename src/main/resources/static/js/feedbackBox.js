$(function() {
	window.addEventListener('resize', debounce(rePositionFbBoxBottom, 20), true);
	
	var screenWidth = $(window).width();
	var mobileWidthThreshold = 425;
	
	var body = $('body');
	var mainContainer = $('#mainContainer');
	var feedbackBox = $('#feedbackBox');
	var feedbackHeader = $('#feedbackBox #feedbackHeader');	
	var feedbackHeaderText = $('#feedbackBox #feedbackHeader span');	
	var feedbackBody = $('#feedbackBox #feedbackBody');
	
	var txtEmail = feedbackBody.find('#txtFbEmail');
	var txtMessage = feedbackBody.find('#txtFbMessage');
	
	var closedBottomHeight = (-feedbackBody.outerHeight());
	
	var shown = false;
	
	// For feedback form to not be scroll-through on mobile devices 
	feedbackBody.on('touchmove', function(e){
		e.preventDefault();
	});
	
	body.on('touchend', function(e){		
		if(shown){
			if($(feedbackBox).has(e.target).length < 1)			
				setTimeout(() => hideFeedbackBox(), 100);			
		}			
	});
	
	feedbackHeader.click(function() {
		if(!shown)				
			showFeedbackBox();
		else
			hideFeedbackBox();		
	});
	
	feedbackBox.click(() => {
		/*if(txtEmail.is(":focus") || txtMessage.is(":focus")){
			txtEmail.val('click on txt');
			toggleFbBoxPositionAbsolute(true);
			positionFbBoxMobileShown(true);			
		}else{
			txtEmail.val('click on body');
			toggleFbBoxPositionAbsolute(false);
			positionFbBoxMobileShown(false);			
		}	*/		
	});
	
	// this is triggered before resize due to delay
/*	txtEmail.focus(() => {
		//console.log('focus');
		positionFbBoxMobileShown();
		toggleFbBoxPositionAbsolute(true);
		//txtEmail.val('focus');
	});*/
	
	function toggleFbBoxPositionAbsolute(status){
		if(status){
			feedbackBox.css('position', 'absolute');
		}else{
			feedbackBox.css('position', 'fixed');			
		}
	} 
	
	function showFeedbackBox(){
		screenWidth = $(window).width();
		
		if(screenWidth <= mobileWidthThreshold){
			positionFbBoxMobileShown(0);	
			
			feedbackHeaderText.show();					
			feedbackBox.css('width', '100%');				
			
			mainContainer.css('filter', 'blur(10px)');
			mainContainer.css('pointer-events', 'none');			
		}else
			feedbackBox.animate({bottom: '0'},'fast', null);
		
		shown = true;
	}
	
	function hideFeedbackBox(){		
		screenWidth = $(window).width();		
		closedBottomHeight = (-feedbackBody.outerHeight());
		
		console.log('screenWidth: ' + screenWidth);
		
		feedbackBox.removeAttr('style');
		feedbackBody.removeAttr('style');
		mainContainer.removeAttr('style');	
		
		// Add some delay so we don't activate any components like buttons 
		// by mistake when tapping out
		if(screenWidth <= mobileWidthThreshold)						
			feedbackHeaderText.hide();	
		else{									
			feedbackHeaderText.show();		
			
			// Reset bottom to '0' before bringing it downward in case this
			// is a direct resize from mobile mode to desktop mode 
			feedbackBox.css('bottom', 0);			
			feedbackBox.animate({bottom: closedBottomHeight},'fast', null);
		}		
		shown = false;
	}
	
	function positionFbBoxMobileShown(virtualKeyboardHeight) {
		//var verticalMargin = (window.innerHeight - feedbackBox.height() - virtualKeyboardHeight) / 2;
		var verticalMargin = 3;
		
		txtMessage.val('window.innerHeight: ' + window.innerHeight
		+'\navailHeight: ' + window.screen.availHeight
		+'\nfeedbackBox.height(): ' + feedbackBox.height()
		+'\nverticalMargin: ' + verticalMargin);
		txtMessage.val(txtMessage.val() + '\nPosition: ' + feedbackBox.css('position'));
		
		/*if (navigator.userAgent.match(/(iPod|iPhone)/) && assumeKeyboardShownIOS){
			// 270 is the best assumption we can make of the virtual keyboard height
			// home info: https://medium.com/@im_rahul/safari-and-position-fixed-978122be5f29 	
			verticalMargin -= 270 / 2;
		}*/	
		
		/*if(!txtEmail.is(":focus") && !txtMessage.is(":focus"))
			toggleFbBoxPositionAbsolute(true);
		else
			toggleFbBoxPositionAbsolute(false);*/
										
		feedbackBox.css('top', verticalMargin + 'rem');
		feedbackBox.css('left', '0');
		feedbackBox.css('bottom', 'auto');
	}
	
	function rePositionFbBoxBottom() {
		//console.log('1. shown? ' + shown);
		screenWidth = $(window).width();	
		
		if(shown){
			if(!txtEmail.is(":focus") && !txtMessage.is(":focus"))
				hideFeedbackBox();
			else if(screenWidth <= mobileWidthThreshold)
				positionFbBoxMobileShown(0);
		}else{
			if(screenWidth <= mobileWidthThreshold)
				feedbackHeaderText.hide();	
			else
				feedbackHeaderText.show();		
		}
				
				
		if(!txtEmail.is(":focus") && !txtMessage.is(":focus") && 
			(screenWidth > mobileWidthThreshold))	{
			closedBottomHeight = (-feedbackBody.outerHeight());	
			feedbackBox.css('bottom', closedBottomHeight);	
		}	
	}
	
	function debounce(func, interval) {
	    var lastCall = -1;
	    return function() {
	        clearTimeout(lastCall);
	        var args = arguments;
	        var self = this;
	        lastCall = setTimeout(function() {
	            func.apply(self, args);
	        }, interval);
	    };
	}
	
	$('#btnFbSubmit').click(function() {
		var email = $('#txtFbEmail').val();
		var message = $('#txtFbMessage').val();
		
		$.post('/feedback', {email: email, message: message}, function(data){
			if(data == true){
				console.log('Thanks for your feedback!');
			}			
		}, 'json');
	});
});
$(function() {
	window.addEventListener('resize', debounce(rePositionFeedbackBox, 20), true);
	
	var screenWidth = $(window).width();
	var mobileWidthThreshold = 425;
	
	var body = $('body');
	var mainContainer = $('#mainContainer');
	var feedbackBox = $('#feedbackBox');
	var feedbackHeader = $('#feedbackBox #feedbackHeader');	
	var feedbackHeaderText = $('#feedbackBox #feedbackHeader span');	
	var feedbackBody = $('#feedbackBox #feedbackBody');
	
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
	
	function showFeedbackBox(){
		screenWidth = $(window).width();
		
		if(screenWidth <= mobileWidthThreshold){
			var verticalMargin = (window.innerHeight - feedbackBox.height()) / 2;
			
			feedbackHeaderText.show();
			feedbackBox.css('top', verticalMargin + 'px');
			feedbackBox.css('left', '0');
			feedbackBox.css('width', '100%');	
			feedbackBox.css('bottom', 'auto');	
			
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
	
	function rePositionFeedbackBox() {
		console.log('1. shown? ' + shown);
		screenWidth = $(window).width();	
		
		if(shown)
			hideFeedbackBox();			
		else{
			if(screenWidth <= mobileWidthThreshold)
				feedbackHeaderText.hide();	
			else
				feedbackHeaderText.show();		
		}
					
		closedBottomHeight = (-feedbackBody.outerHeight());	
		feedbackBox.css('bottom', closedBottomHeight);	
		
		console.log('2. shown? ' + shown);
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
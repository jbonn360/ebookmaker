$(function() {
	window.addEventListener('resize', debounce(rePositionFeedbackBox, 20), true);
	
	var screenWidth = $(window).width();
	
	var mainContainer = $('#mainContainer');
	var feedbackBox = $('#feedbackBox');
	var feedbackHeader = $('#feedbackBox #feedbackHeader');		
	var feedbackBody = $('#feedbackBox #feedbackBody');
	var closedBottomHeight = (-feedbackBody.outerHeight());
	
	var shown = false;
	
	// For feedback form to not be scroll-through on mobile devices 
	feedbackBody.on('touchmove', function(e){
		e.preventDefault();
	});
	
	feedbackHeader.click(function() {
		if(!shown)				
			showFeedbackBox();
		else
			hideFeedbackBox();		
	});
	
	function showFeedbackBox(){
		screenWidth = $(window).width();
		
		if(screenWidth <= 425){
			var verticalMargin = (window.innerHeight - feedbackBox.height()) / 2;
			
			feedbackBox.css('top', verticalMargin + 'px');
			feedbackBox.css('left', '0');
			feedbackBox.css('width', '100%');
			mainContainer.css('filter', 'blur(10px)');
			mainContainer.css('pointer-events', 'none');
			
		}else{
			feedbackBox.animate({bottom: '0'},'fast', null);
		}
		
		shown = true;
	}
	
	function hideFeedbackBox(){		
		screenWidth = $(window).width();		
		closedBottomHeight = (-feedbackBody.outerHeight());
		
		if(screenWidth <= 425){
			feedbackBox.removeAttr('style');
			feedbackBody.removeAttr('style');	
			mainContainer.removeAttr('style');		
		}else{						
			feedbackBox.animate({bottom: closedBottomHeight},'fast', null);
		}
				
		shown = false;
	}
	
	function rePositionFeedbackBox() {
		if(shown){
			hideFeedbackBox();
			
			//Clean up, just in case
			feedbackBox.removeAttr('style');
			feedbackBody.removeAttr('style');	
			mainContainer.removeAttr('style');			
		}		
		
		closedBottomHeight = (-feedbackBody.outerHeight());	
		feedbackBox.css('bottom', closedBottomHeight);	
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
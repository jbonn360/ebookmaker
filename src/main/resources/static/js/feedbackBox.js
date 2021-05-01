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
	
	body.on('touchmove', function(e){
		if(shown){
			e.preventDefault();
		}			
	});
	
	body.on('touchend', function(){
		if(shown){
			hideFeedbackBox();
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
		
		// Add some delay so we don't activate any components like buttons 
		// by mistake when tapping out
		if(screenWidth <= mobileWidthThreshold){				
			setTimeout(
				() => {
					feedbackHeaderText.hide();
					feedbackBox.removeAttr('style');
					feedbackBody.removeAttr('style');
					mainContainer.removeAttr('style');
					shown = false;
				}, 60);			
		}else{						
			feedbackBox.animate({bottom: closedBottomHeight},'fast', null);
			shown = false;
		}
	}
	
	function rePositionFeedbackBox() {
		if(shown){
			screenWidth = $(window).width();	
			
			hideFeedbackBox();
			
			//Clean up, just in case
			feedbackBox.removeAttr('style');
			feedbackBody.removeAttr('style');	
			mainContainer.removeAttr('style');		
			
			/*if(screenWidth <= mobileWidthThreshold){	
				feedbackHeaderText.hide();
			}*/
		}/*else{
			if(screenWidth > mobileWidthThreshold){	
				console.log('go');
				feedbackHeaderText.show();
			}else{
				feedbackHeaderText.hide();
			}
		}*/
		
				
		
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
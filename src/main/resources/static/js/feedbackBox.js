$(function() {
	window.addEventListener('resize', positionFeedbackBox, true);
	
	var screenWidth = $(window).width();
	
	var feedbackBox = $('#feedbackBox');
	var feedbackHeader = $('#feedbackBox #feedbackHeader');		
	var feedbackBody = $('#feedbackBox #feedbackBody');
	var closedBottomHeight = (-feedbackBody.outerHeight());
	var shown = false;
	
	feedbackHeader.click(function() {
		if(!shown){					
			showFeedbackBox(screenWidth);
		}else{
			hideFeedbackBox(screenWidth);
		}	
	});
	
	function showFeedbackBox(screenWidth){
		if(screenWidth <= 425){
			feedbackBox.css('top', '0');
			feedbackBox.css('left', '0');
			feedbackBox.css('bottom', '0');
			feedbackBox.css('width', '100%');
			feedbackBox.css('height', '100%');
			feedbackBody.css('height', '100%');
			
		}else{
			feedbackBox.animate({bottom: '0'},'fast', null);
		}
		
		shown = true;
	}
	
	function hideFeedbackBox(screenWidth){		
		if(screenWidth <= 425){
			/*feedbackBox.css('right', closedBottomHeight);
			feedbackBox.css('bottom', closedBottomHeight);*/
			feedbackBox.removeAttr('style');
			feedbackBody.removeAttr('style');
		}else{			
			closedBottomHeight = (-feedbackBody.outerHeight());
			feedbackBox.animate({bottom: closedBottomHeight},'fast', null);
		}
		
		shown = false;
	}
	
	function positionFeedbackBox() {		
		closedBottomHeight = (-feedbackBody.outerHeight());
	
		if(!shown){
			feedbackBox.css('bottom', closedBottomHeight);
		}		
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
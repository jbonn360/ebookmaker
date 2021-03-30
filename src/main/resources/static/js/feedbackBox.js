$(function() {
	window.addEventListener('resize', positionFeedbackBox, true);
	
	var feedbackBox = $('#feedbackBox');
	var feedbackHeader = $('#feedbackBox #feedbackHeader');		
	var feedbackBody = $('#feedbackBox #feedbackBody');
	var closedBottomHeight = (- feedbackBody.outerHeight());
	var open = false;
	
	
	feedbackHeader.click(function() {
		if(!open){					
			feedbackBox.animate({bottom: '0'},'fast', null);
			open = true;
		}else{
			feedbackBox.animate({bottom: closedBottomHeight},'fast', null);
			open = false;
		}	
	});
	
	function positionFeedbackBox() {		
		closedBottomHeight = (- feedbackBody.outerHeight());
		
		console.log(feedbackBox.css('bottom'));
	
		if(!open){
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
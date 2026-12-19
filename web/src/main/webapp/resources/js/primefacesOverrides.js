var highlightDelay = 2000;

PrimeFaces.clearSelection = function() {
    if(window.getSelection) {
        if(window.getSelection().empty) {
            window.getSelection().empty();
        } else if(window.getSelection().removeAllRanges && window.getSelection().rangeCount > 0 && window.getSelection().getRangeAt(0).getClientRects().length > 0) {
            window.getSelection().removeAllRanges();
        }
    }
    else if(document.selection && document.selection.empty) {
        try {
            document.selection.empty();
        } catch(error) {
            //ignore IE bug
        }
    }
};

PrimeFaces.ajax.AjaxUtils.send = function(cfg) {
  PrimeFaces.debug('Initiating ajax request.');

  if (cfg.onstart) {
    var retVal = cfg.onstart.call(this, cfg);
    if (retVal == false) {
      PrimeFaces.debug('Ajax request cancelled by onstart callback.');

      //remove from queue
      if (!cfg.async) {
        PrimeFaces.ajax.Queue.poll();
      }

      return; //cancel request
    }
  }

  var form = null, sourceId = null;

  //source can be a client id or an element defined by this keyword
  if (typeof (cfg.source) == 'string') {
    sourceId = cfg.source;
  } else {
    sourceId = $(cfg.source).attr('id');
  }

  if (cfg.formId) {
    form = $(PrimeFaces.escapeClientId(cfg.formId)); //Explicit form is defined
  } else {
    form = $(PrimeFaces.escapeClientId(sourceId)).parents('form:first'); //look for a parent of source

    //source has no parent form so use first form in document
    if (form.length == 0) {
      form = $('form').eq(0);
    }
  }

  PrimeFaces.debug('Form to post ' + form.attr('id') + '.');

  var postURL = form.attr('action'), encodedURLfield = form.children("input[name='javax.faces.encodedURL']"), postParams = [];

  //portlet support
  var pForms = null;
  if (encodedURLfield.length > 0) {
    postURL = encodedURLfield.val();
    pForms = $('form[action="' + form.attr('action') + '"]'); //find forms of the portlet
  }

  PrimeFaces.debug('URL to post ' + postURL + '.');

  //partial ajax
  postParams.push({
      name : PrimeFaces.PARTIAL_REQUEST_PARAM,
      value : true
  });

  //source
  postParams.push({
      name : PrimeFaces.PARTIAL_SOURCE_PARAM,
      value : sourceId
  });

  //process
  var process = [];
  if (cfg.process) {
    process.push(cfg.process);
  }
  if (cfg.ext && cfg.ext.process) {
    process.push(cfg.ext.process);
  }

  //process selector
  if (cfg.processSelector) {
    $.merge(process, PrimeFaces.ajax.AjaxUtils.findComponents(cfg.processSelector));
  }

  var processIds = process.length > 0 ? process.join(' ') : '@all';
  postParams.push({
      name : PrimeFaces.PARTIAL_PROCESS_PARAM,
      value : processIds
  });

  //update
  var update = [];
  if (cfg.update) {
    update.push(cfg.update);
  }
  if (cfg.ext && cfg.ext.update) {
    update.push(cfg.ext.update);
  }

  //update selector
  if (cfg.updateSelector) {
    $.merge(update, PrimeFaces.ajax.AjaxUtils.findComponents(cfg.updateSelector));
  }

  if (update.length > 0) {
    postParams.push({
        name : PrimeFaces.PARTIAL_UPDATE_PARAM,
        value : update.join(' ')
    });
  }

  //behavior event
  if (cfg.event) {
    postParams.push({
        name : PrimeFaces.BEHAVIOR_EVENT_PARAM,
        value : cfg.event
    });

    var domEvent = cfg.event;

    if (cfg.event == 'valueChange')
      domEvent = 'change';
    else if (cfg.event == 'action')
      domEvent = 'click';

    postParams.push({
        name : PrimeFaces.PARTIAL_EVENT_PARAM,
        value : domEvent
    });
  } else {
    postParams.push({
        name : sourceId,
        value : sourceId
    });
  }

  //params
  if (cfg.params) {
    $.merge(postParams, cfg.params);
  }
  if (cfg.ext && cfg.ext.params) {
    $.merge(postParams, cfg.ext.params);
  }

  /**
   * Only add params of process components and their children
   * if partial submit is enabled(undefined or true) and there are components to process partially
   */
  if (cfg.partialSubmit != false && processIds != '@all') {
    var hasViewstate = false;

    if (processIds != '@none') {
      var processIdsArray = processIds.split(' ');

      $.each(processIdsArray, function(i, item) {
        var jqProcess = $(PrimeFaces.escapeClientId(item)), componentPostParams = null;

        if (jqProcess.is('form')) {
          componentPostParams = _serializeArray(jqProcess, cfg);
          hasViewstate = true;
        } else if (jqProcess.is(':input')) {
          componentPostParams = _serializeArray(jqProcess, cfg);
        } else {
          componentPostParams = _serializeArray(jqProcess.find(':input'), cfg);
        }

        $.merge(postParams, componentPostParams);
      });
    }

    //add viewstate if necessary
    if (!hasViewstate) {
      postParams.push({
          name : PrimeFaces.VIEW_STATE,
          value : form.children("input[name='javax.faces.ViewState']").val()
      });
    }

  } else {
    $.merge(postParams, _serializeArray(form, cfg));
  }

  //serialize
  var postData = $.param(postParams);

  PrimeFaces.debug('Post Data:' + postData);

  var xhrOptions = {
      url : postURL,
      type : "POST",
      cache : false,
      dataType : "xml",
      data : postData,
      portletForms : pForms,
      source : cfg.source,
      beforeSend : function(xhr) {
        // counted here unless it is a background request, released by _releaseAjaxWait before any callback that could throw
        xhr.ctsmsWaitCounted = showWaitDialog(!xhrOptions.global);
        xhr.setRequestHeader('Faces-Request', 'partial/ajax');
      },
      error : function(xhr, status, errorThrown) {

        _releaseAjaxWait(xhr);
        resetSessionTimers();

        if (cfg.onerror) {
          cfg.onerror.call(xhr, status, errorThrown);
        }

        PrimeFaces.error('Request return with error:' + status + '.');
      },
      success : function(data, status, xhr) {

        _releaseAjaxWait(xhr);
        resetSessionTimers();

        PrimeFaces.debug('Response received succesfully.');

        var parsed;

        //call user callback
        if (cfg.onsuccess) {
          parsed = cfg.onsuccess.call(this, data, status, xhr);
        }

        //extension callback that might parse response
        if (cfg.ext && cfg.ext.onsuccess && !parsed) {
          parsed = cfg.ext.onsuccess.call(this, data, status, xhr);
        }

        //do not execute default handler as response already has been parsed
        if (parsed) {
          return;
        } else {
          PrimeFaces.ajax.AjaxResponse.call(this, data, status, xhr);
        }

        PrimeFaces.debug('DOM is updated.');
      },
      complete : function(xhr, status) {

        // already released in success or error, unless the request ended otherwise
        _releaseAjaxWait(xhr);
        resetSessionTimers();

        if (cfg.oncomplete) {
          cfg.oncomplete.call(this, xhr, status, this.args);
        }

        if (cfg.ext && cfg.ext.oncomplete) {
          cfg.ext.oncomplete.call(this, xhr, status, this.args);
        }

        PrimeFaces.debug('Response completed.');

        if (!cfg.async) {
          PrimeFaces.ajax.Queue.poll();
        }
      }
  };

  xhrOptions.global = cfg.global == true || cfg.global == undefined ? true : false;

  $.ajax(xhrOptions);
};

/**
 * Releases the wait dialog count of a request exactly once. Called first thing in success and error: jQuery skips complete
 * when a callback or the response processing throws, which would leave the request counted and the dialog shown.
 */
function _releaseAjaxWait(xhr) {
  if (xhr == null || xhr.ctsmsWaitReleased) {
    return;
  }
  xhr.ctsmsWaitReleased = true;
  hideWaitDialog(xhr.ctsmsWaitCounted);
}

function _serializeArray(jqProcess, cfg) {
  var componentPostParams;
  var includeDisabled = false;
  var i;
  if (cfg != null && 'params' in cfg && cfg.params != null) {
	for (i = 0; i < cfg.params.length; i++) {
	  if (cfg.params[i].name == 'includeDisabled') {
		includeDisabled = cfg.params[i].value;
		break;
	  }
	}
  }
  if (includeDisabled) {
    var fields = jqProcess.filter(':disabled');
    fields.prop('disabled', false);
    componentPostParams = jqProcess.serializeArray();
    fields.prop('disabled', true);
  } else {
	componentPostParams = jqProcess.serializeArray();
  }
  return componentPostParams;
}

function _highlightText(jq) {

  if (jq != null) {
    jq.highlightTextarea({
      words : [

      {
          color : '#ffff00',
          words : [ '\\s+(?=\\S)' ]

      },

      {
          color : '#ff0000',
          words : [ '\\s+$' ]
      },

      ]
    });

  }

}

// While a dropdown opens, jQuery UI keeps its panel in a wrapper element ("ui-effects-wrapper") for the time of the effect.
// The widget of a re-rendered dropdown looks for the old panel among the children of body only, so a re-render in that time
// left the old panel in the page (hidden, with the same id as the new one).
(function() {
  var init = PrimeFaces.widget.SelectOneMenu.prototype.init;
  PrimeFaces.widget.SelectOneMenu.prototype.init = function(cfg) {
    jQuery(document.body).children('.ui-effects-wrapper').has(PrimeFaces.escapeClientId(cfg.id + '_panel')).remove();
    init.call(this, cfg);
  };
})();

// A widget inside a hidden container (e.g. a collapsed fieldset) is rendered when the container is shown, by an onshow handler
// of the container's widget. But the widgets of a page part are created in document order, the container's own widget last,
// so after an ajax update the html editor of a collapsed fieldset found no fieldset widget and was never rendered.
// Handlers for a container without widget wait on its element, and the container's widget takes them over.
function addHiddenContainerOnshowHandler(jq, handler) {
  var hiddenParent = jq.parents('.ui-hidden-container:first'), hiddenParentWidget = hiddenParent.data('widget');
  if (hiddenParentWidget) {
    hiddenParentWidget.addOnshowHandler(handler);
  } else {
    hiddenParent.data('pendingOnshowHandlers', (hiddenParent.data('pendingOnshowHandlers') || []).concat([ handler ]));
  }
}

(function() {
  var init = PrimeFaces.widget.Fieldset.prototype.init;
  PrimeFaces.widget.Fieldset.prototype.init = function(cfg) {
    init.call(this, cfg);
    var pending = this.jq.data('pendingOnshowHandlers');
    if (pending) {
      this.jq.removeData('pendingOnshowHandlers');
      this.onshowHandlers = this.onshowHandlers.concat(pending);
    }
  };
})();

PrimeFaces.widget.Editor.prototype.init = function(cfg) {
  PrimeFaces.widget.BaseWidget.prototype.init.call(this, cfg);
  this.jqInput = $(this.jqId + '_input');
  var _self = this;
  if (this.jq.is(':visible')) {
    this.render();
  } else {
    addHiddenContainerOnshowHandler(this.jq, function() {
      return _self.render();
    });
  }
};

// Selecting a button unchecked the previous one with a "change" event, so the ajax behaviour sent a first request without
// any value ("" for the page number of the paginator, a NullPointerException on the int setter), before the request with
// the new value. Uncheck the previous button silently and fire "change" for the selected one only.
PrimeFaces.widget.SelectOneButton.prototype.select = function(button) {
  this.buttons.filter('.ui-state-active').removeClass('ui-state-active ui-state-hover').children(':radio').removeAttr('checked');
  button.addClass('ui-state-active').children(':radio').attr('checked', 'checked').change();
};

PrimeFaces.widget.Spinner.prototype.spin = function(step) {
  var newValue = this.value;
  if(jQuery.trim(newValue) == '') {
      newValue = 0;
    } else {
      newValue = newValue + step;
    }

    if(this.cfg.min != undefined && newValue < this.cfg.min) {
        newValue = this.cfg.min;
    }

    if(this.cfg.max != undefined && newValue > this.cfg.max) {
        newValue = this.cfg.max;
    }

    this.input.val(newValue);
    this.value = newValue;
    this.input.attr('aria-valuenow', newValue);

    this.input.change();
};

PrimeFaces.widget.Spinner.prototype.updateValue = function() {
    var value = this.input.val();

    if(jQuery.trim(value) == '') {
        if(this.cfg.min != undefined)
            this.value = this.cfg.min;
        else
            this.value = ''; 
    }
    else {
        if(this.cfg.step)
            value = parseFloat(value);
        else
            value = parseInt(value);

        if(!isNaN(value)) {
            this.value = value;
        }
    }
};

PrimeFaces.widget.Spinner.prototype.initValue = function() {
    var value = this.input.val();

    if(jQuery.trim(value) == '') {
        if(this.cfg.min != undefined)
            this.value = this.cfg.min;
        else
            this.value = '';
    }
    else {
        if(this.cfg.prefix)
            value = value.split(this.cfg.prefix)[1];

        if(this.cfg.suffix)
            value = value.split(this.cfg.suffix)[0];

        if(this.cfg.step)
            this.value = parseFloat(value);
        else
            this.value = parseInt(value);
    }
};

PrimeFaces.widget.Spinner.prototype.getValue = function() {
  return this.input.val();
}

PrimeFaces.widget.Spinner.prototype.setValue = function(value) {
  this.input.val(value);
}

PrimeFaces.widget.InputTextarea = PrimeFaces.widget.BaseWidget.extend({

    init: function(cfg) {
        this._super(cfg);

        this.cfg.rowsDefault = this.jq.attr('rows');
        this.cfg.colsDefault = this.jq.attr('cols');

        //Visuals
        PrimeFaces.skinInput(this.jq);

        //AutoResize
        if(this.cfg.autoResize) {
            this.setupAutoResize();
        }

        if($.browser.msie || /Edge/.test(navigator.userAgent)) {
        	this.jq.css('width','720px');
        	this.jq.resizable();
        }

        //max length
        if(this.cfg.maxlength) {
            this.applyMaxlength();
        }

        //Client behaviors
        if(this.cfg.behaviors) {
            PrimeFaces.attachBehaviors(this.jq, this.cfg.behaviors);
        }

        //Counter
        if(this.cfg.counter) {
            var _self = this;
            $(function() {
                _self.counter = _self.cfg.counter ? $(PrimeFaces.escapeClientId(_self.cfg.counter)) : null;
                _self.cfg.counterTemplate = _self.cfg.counterTemplate||'{0}';

                _self.updateCounter();
            });
        }
    },

    setupAutoResize: function() {
        var _self = this;

        this.jq.keyup(function() {
            _self.resize();
        }).focus(function() {
            _self.resize();
        }).blur(function() {
            _self.resize();
        });
    },

    resize: function() {
        var linesCount = 0,
        lines = this.jq.val().split('\n');

        for(var i = lines.length-1; i >= 0 ; --i) {
            linesCount += Math.floor((lines[i].length / this.cfg.colsDefault) + 1);
        }

        var newRows = (linesCount >= this.cfg.rowsDefault) ? (linesCount + 1) : this.cfg.rowsDefault;

        this.jq.attr('rows', newRows);
    },

    applyMaxlength: function() {
        var _self = this;

        this.jq.keyup(function(e) {
            var value = _self.jq.val(),
            length = value.length;

            if(length > _self.cfg.maxlength) {
                _self.jq.val(value.substr(0, _self.cfg.maxlength));
            }

            if(_self.counter) {
                _self.updateCounter();
            }
        });
    },

    updateCounter: function() {
        var value = this.jq.val(),
        length = value.length;

        if(this.counter) {
            var remaining = this.cfg.maxlength - length,
            remainingText = this.cfg.counterTemplate.replace('{0}', remaining);

            this.counter.html(remainingText);
        }
    }
});

PrimeFaces.widget.InputTextarea.prototype.getValue = function() {
  return this.jq.val();
}

PrimeFaces.widget.InputTextarea.prototype.setValue = function(value) {
  this.jq.val(value);
}

PrimeFaces.widget.InputText = PrimeFaces.widget.BaseWidget.extend({

  init : function(cfg) {
    this._super(cfg);

    //Client behaviors
    if (this.cfg.behaviors) {
      PrimeFaces.attachBehaviors(this.jq, this.cfg.behaviors);
    }

    //Visuals
    PrimeFaces.skinInput(this.jq);

    if (HIGHLIGHT_TEXT_INPUT) {
	    //setTimeout(_highlightText.bind(null,this.jq),highlightDelay);
	    var jq = this.jq;
	    setTimeout(function(){_highlightText(jq);},highlightDelay);
    }
  }
});

PrimeFaces.widget.InputText.prototype.getValue = function() {
  return this.jq.val();
}

PrimeFaces.widget.InputText.prototype.setValue = function(value) {
  this.jq.val(value);
}

PrimeFaces.widget.InputText.prototype.enable = function() {
  this.jq.removeClass('ui-state-disabled');

  this.jq.removeAttr('disabled');
}

PrimeFaces.widget.InputText.prototype.disable = function() {
  this.jq.addClass('ui-state-disabled');

  this.jq.attr("disabled", "disabled");
}

PrimeFaces.widget.TabView.prototype.setTabTitle = function(index, title) {
  if (index != null && index >= 0 && index < this.getLength()) {
    this.navContainer.children()[index].firstChild.firstChild.nodeValue = title;
  }
}
PrimeFaces.widget.TabView.prototype.emphasizeTab = function(index, emphasize) {
  if (index != null && index >= 0 && index < this.getLength()) {
    var tabTitle = this.navContainer.children()[index];
    tabTitle.className = tabTitle.className.replace(/(?:^|\s)ctsms-tabtitle-emphasized(?!\S)/g, '');
    tabTitle.className = tabTitle.className.replace(/(?:^|\s)ctsms-tabtitle(?!\S)/g, '');
    if (emphasize) {

      tabTitle.className += ' ctsms-tabtitle-emphasized';
    } else {

      tabTitle.className += ' ctsms-tabtitle';
    }
  }
}

PrimeFaces.widget.TabView.prototype.getTabTitle = function(index) {
  if (index != null && index >= 0 && index < this.getLength()) {
    return this.navContainer.children()[index].firstChild.firstChild.nodeValue;
  } else {
    return '';
  }
}

//http://forum.primefaces.org/viewtopic.php?f=3&t=17987
// Approach A: clear stale panel HTML and show a loading placeholder immediately,
// but defer onTabShow until content is loaded (avoids changeXxx racing an empty panel).
PrimeFaces.widget.TabView.prototype.loadDynamicTab = function(newPanel) {
    var _self = this,
    options = {
        source: this.id,
        process: this.id + "_activeIndex",
        update: this.id
    },
    tabindex = newPanel.index(),
    onTabShow = this.cfg.onTabShow,
    // Keep previous nodes so a failed/aborted request can restore the pane.
    previousContents = newPanel.contents().detach();

    newPanel.html(
        '<div class="ctsms-tab-loading">' +
            '<span class="ctsms-field-icon ctsms-icon-loading"></span>' +
        '</div>'
    );

    // Show loading state now; suppress onTabShow until AJAX content is in place.
    // always restore cfg.onTabShow — show()/onshowHandlers must not leave it null.
    this.cfg.onTabShow = null;
    try {
        this.show(newPanel);
    } catch (e) {
        if (window.console && console.error) {
            console.error(e);
        }
    } finally {
        this.cfg.onTabShow = onTabShow;
    }

    function restorePreviousContents() {
        if (previousContents) {
            newPanel.empty().append(previousContents);
            previousContents = null;
        }
    }

    options.onsuccess = function(responseXML) {
        var xmlDoc = $(responseXML.documentElement),
        updates = xmlDoc.find("update");

        for(var i=0; i < updates.length; i++) {
            var update = updates.eq(i),
            id = update.attr('id'),
            content = update.text();

            if(id == _self.id){
                previousContents = null;
                newPanel.html(content);

                if(_self.cfg.cache) {
                    _self.markAsLoaded(newPanel);
                }
            }
            else {
                PrimeFaces.ajax.AjaxUtils.updateElement.call(this, id, content);
            }
        }

        PrimeFaces.ajax.AjaxUtils.handleResponse.call(this, xmlDoc);

        return true;
    };

    options.onerror = function(status, errorThrown) {
        restorePreviousContents();
    };

    options.oncomplete = function(xhr, status) {
        // Must not throw: AjaxUtils.send polls the queue only after oncomplete returns.
        try {
            if (status !== 'success') {
                // Covers error/abort/timeout; onerror may already have restored.
                restorePreviousContents();
                return;
            }

            // Success without a panel update would leave the spinner; restore instead.
            if (previousContents) {
                restorePreviousContents();
                return;
            }

            // Use the callback captured for this request, and only if this panel is still active.
            if (onTabShow && tabindex == _self.getActiveIndex()) {
                onTabShow.call(_self, newPanel);
            }
        } catch (e) {
            if (window.console && console.error) {
                console.error(e);
            }
        }
    };

    options.params = [
        {name: this.id + '_contentLoad', value: true},
        {name: this.id + '_newTab', value: newPanel.attr('id')},
        {name: this.id + '_tabindex', value: tabindex}
    ];

    if(this.hasBehavior('tabChange')) {
        var tabChangeBehavior = this.cfg.behaviors['tabChange'];

        tabChangeBehavior.call(this, newPanel, options);
    }
    else {
        PrimeFaces.ajax.AjaxRequest(options);
    }
};

PrimeFaces.widget.Dialog.prototype.getTitle = function() {

  return this.titlebar.children()[0].firstChild.nodeValue;
}
PrimeFaces.widget.Dialog.prototype.setTitle = function(title) {

  this.titlebar.children()[0].firstChild.nodeValue = title;
}

PrimeFaces.widget.SelectBooleanCheckbox.prototype.getValue = function() {

  return this.input.is(':checked');

}

PrimeFaces.widget.SelectBooleanCheckbox.prototype.setValue = function(value) {
  if (value) {
    this.check();
  } else {
    this.uncheck();
  }
}

// PF 3.3.1 BaseWidget.refresh() re-runs init/bindEvents without unbinding.
// After AJAX that can stack handlers on surviving nodes; clear first.
PrimeFaces.widget.SelectManyCheckbox.prototype.refresh = function(cfg) {
  if (this.outputs) {
    this.outputs.unbind();
  }
  if (this.inputs) {
    this.inputs.unbind();
  }
  if (this.labels) {
    this.labels.unbind();
  }
  return this.init(cfg);
}

PrimeFaces.widget.SelectOneRadio.prototype.refresh = function(cfg) {
  if (this.outputs) {
    this.outputs.unbind();
  }
  if (this.inputs) {
    this.inputs.unbind();
  }
  if (this.labels) {
    this.labels.unbind();
  }
  return this.init(cfg);
}

// Tooltip tips are moved to document.body; unbind old target handlers on ajax refresh.
PrimeFaces.widget.Tooltip.prototype.refresh = function(cfg) {
  if (this.target && this.cfg) {
    if (this.cfg.showEvent) {
      this.target.unbind(this.cfg.showEvent);
    }
    if (this.cfg.hideEvent) {
      this.target.unbind(this.cfg.hideEvent);
    }
  }
  if (this.timeout) {
    clearTimeout(this.timeout);
  }
  return this.init(cfg);
}

var ctsmsTooltipInit = PrimeFaces.widget.Tooltip.prototype.init;
PrimeFaces.widget.Tooltip.prototype.init = function(cfg) {
  // A tooltip without content shows the title of its target. PrimeFaces inserts that title as HTML
  // (CVE-2020-10544), here it is inserted as text before, so PrimeFaces finds a content already.
  var jqId = PrimeFaces.escapeClientId(cfg.id);
  $(document.body).children(jqId).remove(); // the tip of a previous rendering, as PrimeFaces removes it
  var tip = $(jqId);
  if ($.trim(tip.html()) == '') {
    var title = $(PrimeFaces.escapeClientId(cfg.target)).attr('title');
    if (title) {
      tip.text(title);
    }
  }
  ctsmsTooltipInit.apply(this, arguments);
  this.jq.data('ctsmsTooltip', this);
}

// An ajax update can replace or drop a tooltip target while its tip is shown
// (mouseout never fires) and the tip in document.body is left over.
jQuery(document).ajaxComplete(function() {
  $(document.body).children('.ui-tooltip').each(function() {
    var tip = $(this);
    var widget = tip.data('ctsmsTooltip');
    if (!widget) {
      return;
    }
    var target = widget.target;
    var detached = !target || target.length == 0 || !$.contains(document.documentElement, target[0]);
    if (detached || !target.is(':visible')) {
      if (widget.timeout) {
        clearTimeout(widget.timeout);
      }
      tip.stop(true, true);
      if (detached) {
        tip.remove();
      } else {
        tip.hide();
      }
    }
  });
});

PrimeFaces.widget.SelectManyCheckbox.prototype.getValue = function() {

  var result = [];
  $(this.inputs).each(function() {

    var input = $(this);
    if (input.is(':checked')) {
      result.push(input.attr('value'));
    }

  });
  return result;

}

PrimeFaces.widget.SelectManyCheckbox.prototype.setValue = function(value) {

  // apply calculated value may pass null; treat as clear
  if (value == null) {
    value = [];
  }
  if (value instanceof Array) {
    $(this.inputs).each(function() {

      var input = $(this);
      var checkbox = input.parent().next();
      var hasFocus = input.is(':focus');
      var itemValue = input.attr('value');

      var found = false;
      for ( var i = 0; i < value.length; i++) {
		if (value[i] instanceof Array) {
		  throw new Error('value element is an array');
		}
        // option values are strings; calculated selection ids may be numbers
        if (value[i] == itemValue) {
          found = true;
          break;
        }
      }
      if (found) {
        input.attr('checked', 'checked');
        checkbox.children('.ui-chkbox-icon').addClass('ui-icon ui-icon-check');

        if (!hasFocus) {
          checkbox.addClass('ui-state-active');
        }
      } else {
        input.removeAttr('checked');
        checkbox.removeClass('ui-state-active').children('.ui-chkbox-icon').removeClass('ui-icon ui-icon-check');
      }

    });

  }

}

PrimeFaces.widget.SelectOneMenu.prototype.getValue = function() {

  var selectedOption = this.options.filter(':selected');

  return selectedOption.attr('value');

}

PrimeFaces.widget.SelectOneMenu.prototype.setValue = function(value) {

  // apply calculated value returns selection id array; [] / null => clear
  if (value instanceof Array) {
    value = value.length > 0 ? value[0] : null;
  }

  var _self = this;
  var index = -1;
  // null/undefined/'' -> no-selection option (empty string)
  var matchValue = (value == null || value === '') ? '' : value;
  for ( var i = 0; i < _self.options.length; i++) {
    // option values are strings; calculated selection ids may be numbers
    if (_self.options[i].value == matchValue) {
      index = _self.options[i].index;
      break;
    }
  }
  if (index >= 0) {
    _self.selectItem(_self.items.eq(index));
  }

}

PrimeFaces.widget.SelectOneRadio.prototype.getValue = function() {

  var selectedOption = this.inputs.filter(':checked');

  return selectedOption.attr('value');

}

PrimeFaces.widget.SelectOneRadio.prototype.setValue = function(value) {

  // apply calculated value returns selection id array; [] / null => clear
  if (value instanceof Array) {
    value = value.length > 0 ? value[0] : null;
  }

  var _self = this;
  // unselect previous visual
  _self.checkedRadio.removeClass('ui-state-active').children('.ui-radiobutton-icon').removeClass('ui-icon ui-icon-bullet');

  $(this.inputs).each(function() {

    var input = $(this);
    var radio = input.parent().next();

    // option values are strings; calculated selection ids may be numbers
    var found = (value != null && value !== '' && input.attr('value') == value);
    if (found) {
      input.attr('checked', 'checked');
      radio.children('.ui-radiobutton-icon').addClass('ui-icon ui-icon-bullet');

      if (!input.is(':focus')) {
        radio.addClass('ui-state-active');
      }
      _self.checkedRadio = radio;
    } else {
      // must clear other inputs; otherwise several stay :checked and getValue()
      // returns the first (wrong) id — breaks valueEquals / delta after manual change
      input.removeAttr('checked');
      radio.removeClass('ui-state-active').children('.ui-radiobutton-icon').removeClass('ui-icon ui-icon-bullet');
    }

  });

}

PrimeFaces.widget.SelectBooleanCheckbox.prototype.enable = function() {
  if (this.disabled) {
    this.jq.removeClass('ui-state-disabled');
    this.jq.children().removeClass('ui-state-disabled');
    this.disabled = false;
    this.input.removeAttr('disabled');

    var _self = this;
    this.box.mouseover(function() {
      _self.box.addClass('ui-state-hover');
    }).mouseout(function() {
      _self.box.removeClass('ui-state-hover');
    }).click(function() {
      _self.input.trigger('click');
      if($.browser.msie && parseInt($.browser.version) < 9) {
        _self.input.trigger('change');
      }
    });
    this.input.focus(function() {
      if(_self.input.prop('checked')) {
        _self.box.removeClass('ui-state-active');
      }
      _self.box.addClass('ui-state-focus');
    }).blur(function() {
      if(_self.input.prop('checked')) {
        _self.box.addClass('ui-state-active');
      }
      _self.box.removeClass('ui-state-focus');
    }).change(function() {
      if(_self.input.is(':checked')) {
        _self.box.children('.ui-chkbox-icon').addClass('ui-icon ui-icon-check');
        if(!_self.input.is(':focus')) {
          _self.box.addClass('ui-state-active');
        }             
      } else {
        _self.box.removeClass('ui-state-active').children('.ui-chkbox-icon').removeClass('ui-icon ui-icon-check');     
      }
    });
    //toggle state on label click
    this.itemLabel.click(function() {
      _self.toggle();
    });

    //Client Behaviors
    //if(this.cfg.behaviors) {
    //  PrimeFaces.attachBehaviors(this.input, this.cfg.behaviors);
    //}
  }
}

PrimeFaces.widget.SelectBooleanCheckbox.prototype.disable = function() {
  if (!this.disabled) {
    this.jq.addClass('ui-state-disabled');
    this.disabled = true;
    this.input.attr("disabled", "disabled");

    this.box.unbind('mouseover');
    this.box.unbind('mouseout');
    this.box.unbind('click');
    this.input.unbind('focus');
    this.input.unbind('blur');
    this.input.unbind('change');
    this.itemLabel.unbind('click');
  }
}

PrimeFaces.widget.Dialog.prototype.focusFirstInput = function() {
  //leave blank. calendar popup avoided.
}

PrimeFaces.widget.SelectOneMenu.prototype.bindKeyEvents = function() {
  var _self = this;

  this.input.keyup(function(e) {
    var keyCode = $.ui.keyCode, mozilla = $.browser.mozilla;

    switch (e.which) {
    case keyCode.UP:
    case keyCode.LEFT:
    case keyCode.DOWN:
    case keyCode.RIGHT:
      if (mozilla) {
        var highlightedItem = _self.items.filter('.ui-state-highlight');
        _self.options.filter(':selected').removeAttr('selected');
        _self.options.eq(highlightedItem.index()).attr('selected', 'selected');
      }

      e.preventDefault();
      break;

    case keyCode.TAB:
    case keyCode.ESCAPE:
      //do nothing
      break;

    default:
      var currentOption = _self.options.filter(':selected'), item = _self.items.eq(currentOption.index());

      _self.highlightItem(item, true);

      _self.changed = (currentOption.val() != _self.value);

      e.preventDefault();
      break;
    }
  }).keydown(function(e) {
    var keyCode = $.ui.keyCode;

    switch (e.which) {
    case keyCode.UP:
    case keyCode.LEFT:
      var highlightedItem = _self.items.filter('.ui-state-highlight'), prev = highlightedItem.prevAll(':not(.ui-state-disabled):first');

      if (prev.length == 1) {
        _self.highlightItem(prev, true);

        _self.selectItem(prev);

      }

      e.preventDefault();

      break;

    case keyCode.DOWN:
    case keyCode.RIGHT:
      var highlightedItem = _self.items.filter('.ui-state-highlight'), next = highlightedItem.nextAll(':not(.ui-state-disabled):first');

      if (next.length == 1) {
        _self.highlightItem(next, true);

        _self.selectItem(next);
      }

      e.preventDefault();

      break;

    case keyCode.TAB:
    case keyCode.ESCAPE:
      if (_self.panel.is(":visible")) {
        _self.hide();
      }

      if (_self.changed) {
        _self.triggerChange();
      }
      break;

    case keyCode.ENTER:
    case keyCode.NUMPAD_ENTER:
      if (_self.panel.is(":visible")) {
        _self.hide();
      }

      if (_self.changed) {
        _self.triggerChange();
      }

      e.preventDefault();
      break;
    }
  });
}

// A query-builder menu created while its tab is display:none is measured at ~0
// and keeps that inline width after the tab is shown.
if (PrimeFaces.widget.SelectOneMenu && !PrimeFaces.widget.SelectOneMenu.prototype.ctsmsHiddenWidthGuard) {
  var ctsmsSelectOneMenuInit = PrimeFaces.widget.SelectOneMenu.prototype.init;
  PrimeFaces.widget.SelectOneMenu.prototype.ctsmsHiddenWidthGuard = true;
  PrimeFaces.widget.SelectOneMenu.prototype.init = function(cfg) {
    ctsmsSelectOneMenuInit.apply(this, arguments);
    if (!this.jq || !this.jq.is(".ctsms-criterion-tie, .ctsms-criterion-property, .ctsms-criterion-restriction")) {
      return;
    }
    if (this.jq.is(".ctsms-criterion-property") && this.panel) {
      this.panel.addClass("ctsms-criterion-property-panel");
    }
    if (!this.jq.is(":visible") || this.jq.width() < 8) {
      this.jq.css("width", "");
      if (this.label) {
        this.label.css("width", "");
      }
    }
  };
}

// A dropdown whose change starts an ajax update (which may re-render it, eg. a form panel or a
// query builder criterion row) does not reopen before that request completed: the user would
// work in the old widget. Opening it meanwhile is deferred until then, not dropped (a re-render
// refreshes this same widget object, see PrimeFaces.createWidget). Dropdowns without an ajax
// change behavior are not affected.
// Same as PrimeFaces' triggerChange, but the behavior gets an ext oncomplete (PrimeFaces.ab
// passes its second argument on as cfg.ext), so only this menu's own request releases it.
var ctsmsSelectOneMenuTriggerChange = PrimeFaces.widget.SelectOneMenu.prototype.triggerChange;
PrimeFaces.widget.SelectOneMenu.prototype.triggerChange = function(edited) {
  var changeBehavior = this.cfg.behaviors && this.cfg.behaviors.change;
  if (!changeBehavior) {
    return ctsmsSelectOneMenuTriggerChange.apply(this, arguments);
  }
  var menu = this, input = this.input.get(0);
  this.changed = false;
  if (this.cfg.onchange) {
    this.cfg.onchange.call(input);
  }
  this.ctsmsChangePending = true;
  changeBehavior.call(input, undefined, {
    oncomplete: function() {
      menu.ctsmsChangePending = false;
      if (menu.ctsmsShowRequested) {
        menu.ctsmsCancelDeferredShow();
        if (menu.jq.is(':visible')) {
          menu.show();
        }
      }
    }
  });
  if (!edited) {
    this.value = this.options.filter(':selected').val();
  }
}

var ctsmsSelectOneMenuShow = PrimeFaces.widget.SelectOneMenu.prototype.show;
PrimeFaces.widget.SelectOneMenu.prototype.show = function() {
  if (!this.ctsmsChangePending) {
    ctsmsSelectOneMenuShow.apply(this, arguments);
  } else if (this.ctsmsShowRequested) {
    // the panel is still hidden, so PrimeFaces calls show() again: a second click closes
    this.ctsmsCancelDeferredShow();
  } else {
    // dismissed meanwhile by a click outside the menu or by escape (the hidden panel does not
    // get PrimeFaces' own handlers for that): not opened later on
    var menu = this, ns = '.ctsmsDeferredShow' + this.id.replace(/\W/g, '_');
    this.ctsmsShowRequested = true;
    $(document).bind('mousedown' + ns, function(e) {
      if (!menu.jq.is(e.target) && menu.jq.has(e.target).length == 0) {
        menu.ctsmsCancelDeferredShow();
      }
    }).bind('keydown' + ns, function(e) {
      if (e.which == $.ui.keyCode.ESCAPE) {
        menu.ctsmsCancelDeferredShow();
      }
    });
  }
}

PrimeFaces.widget.SelectOneMenu.prototype.ctsmsCancelDeferredShow = function() {
  this.ctsmsShowRequested = false;
  $(document).unbind('.ctsmsDeferredShow' + this.id.replace(/\W/g, '_'));
}

// The section menu's closed label is the option text (section, index, value summary).
// Highlighting a row must not replace it with the row text, which is the progress fraction.
var ctsmsSectionFilterHighlightItem = PrimeFaces.widget.SelectOneMenu.prototype.highlightItem;
PrimeFaces.widget.SelectOneMenu.prototype.highlightItem = function(item, updateLabel) {
  if (this.jq && this.jq.hasClass('ctsms-section-filter')) {
    ctsmsSectionFilterHighlightItem.call(this, item, false);
    if (updateLabel) {
      this.ctsmsSectionFilterLabel(item);
    }
    return;
  }
  ctsmsSectionFilterHighlightItem.apply(this, arguments);
};

var ctsmsSectionFilterSelectItem = PrimeFaces.widget.SelectOneMenu.prototype.selectItem;
PrimeFaces.widget.SelectOneMenu.prototype.selectItem = function(item, silent) {
  ctsmsSectionFilterSelectItem.apply(this, arguments);
  this.ctsmsSectionFilterLabel(item);
};

PrimeFaces.widget.SelectOneMenu.prototype.ctsmsSectionFilterLabel = function(item) {
  if (!this.jq || !this.jq.hasClass('ctsms-section-filter') || !item || !item.length) {
    return;
  }
  var option = this.options.eq(item.index());
  if (option.length) {
    this.setLabel(option.text());
  }
};

PrimeFaces.widget.AutoComplete = PrimeFaces.widget.BaseWidget
        .extend({

            init : function(cfg) {
              this._super(cfg);

              this.panelId = this.jqId + '_panel';
              this.input = $(this.jqId + '_input');
              this.hinput = $(this.jqId + '_hinput');
              this.panel = this.jq.children(this.panelId);
              this.dropdown = this.jq.children('.ui-button');
              this.disabled = this.input.is(':disabled');
              this.active = true;
              this.cfg.pojo = this.hinput.length == 1;
              this.cfg.minLength = this.cfg.minLength != undefined ? this.cfg.minLength : 1;
              this.cfg.delay = this.cfg.delay != undefined ? this.cfg.delay : 300;
              var _self = this;

              //pfs metadata
              this.input.data(PrimeFaces.CLIENT_ID_DATA, this.id);
              this.hinput.data(PrimeFaces.CLIENT_ID_DATA, this.id);

              if (!this.disabled) {
                if (this.cfg.multiple) {
                  this.setupMultipleMode();

                  this.multiItemContainer.data('primefaces-overlay-target', true).find('*').data('primefaces-overlay-target', true);
                } else {
                  //visuals
                  PrimeFaces.skinInput(this.input);

                  if (this.dropdown.length == 0 && HIGHLIGHT_TEXT_INPUT) {
                	var jq = this.input;
                	setTimeout(function(){_highlightText(jq);},highlightDelay);
                  }

                  this.input.data('primefaces-overlay-target', true).find('*').data('primefaces-overlay-target', true);
                  this.dropdown.data('primefaces-overlay-target', true).find('*').data('primefaces-overlay-target', true);
                }

                //core events
                this.bindStaticEvents();

                //client Behaviors
                if (this.cfg.behaviors) {
                  PrimeFaces.attachBehaviors(this.input, this.cfg.behaviors);
                }

                //force selection
                if (this.cfg.forceSelection) {
                  this.setupForceSelection();
                }

                //Panel management
                $(document.body).children(this.panelId).remove();
                this.panel.appendTo(document.body);

                //itemtip
                if (this.cfg.itemtip) {
                  this.itemtip = $(
                          '<div id="' + this.id + '_itemtip" class="ui-autocomplete-itemtip ui-state-highlight ui-widget ui-corner-all ui-shadow"></div>')
                          .appendTo(document.body);
                }

                //Hide overlay on resize
                var resizeNS = 'resize.' + this.id;
                $(window).unbind(resizeNS).bind(resizeNS, function() {
                  if (_self.panel.is(':visible')) {
                    _self.hide();
                  }
                });

                //dialog support
                this.setupDialogSupport();
              }

            },

            /**
             * Binds events for multiple selection mode
             */
            setupMultipleMode : function() {
              var _self = this;
              this.multiItemContainer = this.jq.children('ul');
              this.inputContainer = this.multiItemContainer.children('.ui-autocomplete-input-token');

              this.multiItemContainer.hover(function() {
                $(this).addClass('ui-state-hover');
              }, function() {
                $(this).removeClass('ui-state-hover');
              }).click(function() {
                _self.input.focus();
              });

              //delegate events to container
              this.input.focus(function() {
                _self.multiItemContainer.addClass('ui-state-focus');
              }).blur(function(e) {
                _self.multiItemContainer.removeClass('ui-state-focus');
              });

              //remove token
              $(this.jqId + ' li.ui-autocomplete-token .ui-autocomplete-token-icon').die().live('click', function(e) {
                _self.removeItem(e, $(this).parent());
              });
            },

            setupDialogSupport : function() {
              var dialog = this.jq.parents('.ui-dialog:first');

              if (dialog.length == 1) {
                this.panel.css('position', 'fixed');

                if (this.cfg.itemtip) {
                  this.itemtip.css('position', 'fixed');
                }
              }
            },

            bindStaticEvents : function() {
              var _self = this;

              this.bindKeyEvents();

              this.dropdown.mouseover(function() {
                if (!_self.disabled) {
                  $(this).addClass('ui-state-hover');
                }
              }).mouseout(function() {
                if (!_self.disabled) {
                  $(this).removeClass('ui-state-hover');
                }
              }).mousedown(function() {
                if (!_self.disabled && _self.active) {
                  $(this).addClass('ui-state-active');
                }
              }).mouseup(function() {
                if (!_self.disabled && _self.active) {
                  $(this).removeClass('ui-state-active');

                  _self.search('');
                  _self.input.focus();
                }
              });

              //hide overlay when outside is clicked
              var offset;
              $(document.body).bind(
                      'mousedown.ui-autocomplete',
                      function(e) {
                        if (_self.panel.is(":hidden")) {
                          return;
                        }
                        offset = _self.panel.offset();
                        if (e.target === _self.input.get(0)) {
                          return;
                        }
                        if (e.pageX < offset.left || e.pageX > offset.left + _self.panel.width() || e.pageY < offset.top
                                || e.pageY > offset.top + _self.panel.height()) {
                          _self.hide();
                        }
                      });
            },

            bindKeyEvents : function() {
              var _self = this;

              //bind keyup handler
              this.input.keyup(
                      function(e) {
                        var keyCode = $.ui.keyCode, key = e.which, shouldSearch = true;

                        if (key == keyCode.UP || key == keyCode.LEFT || key == keyCode.DOWN || key == keyCode.RIGHT || key == keyCode.TAB
                                || key == keyCode.SHIFT || key == keyCode.ENTER || key == keyCode.NUMPAD_ENTER) {
                          shouldSearch = false;
                        } else if (_self.cfg.pojo && !_self.cfg.multiple) {
                          _self.hinput.val($(this).val());
                        }

                        if (shouldSearch) {
                          var value = _self.input.val();

                          if (!value.length) {
                            _self.hide();
                          }

                          if (value.length >= _self.cfg.minLength) {

                            //Cancel the search request if user types within the timeout
                            if (_self.timeout) {
                              clearTimeout(_self.timeout);
                            }

                            _self.timeout = setTimeout(function() {
                              _self.search(value);
                            }, _self.cfg.delay);
                          }
                        }

                      }).keydown(function(e) {
                if (_self.panel.is(':visible')) {
                  var keyCode = $.ui.keyCode, highlightedItem = _self.items.filter('.ui-state-highlight');

                  switch (e.which) {
                  case keyCode.UP:
                  case keyCode.LEFT:
                    var prev = highlightedItem.length == 0 ? _self.items.eq(0) : highlightedItem.prevAll('.ui-autocomplete-item:first');

                    if (prev.length == 1) {
                      highlightedItem.removeClass('ui-state-highlight');
                      prev.addClass('ui-state-highlight');

                      if (_self.cfg.itemtip) {
                        _self.showItemtip(prev);
                      }

                      if (_self.cfg.scrollHeight) {
                        _self.alignScrollbar(prev);
                      }
                    }

                    e.preventDefault();
                    break;

                  case keyCode.DOWN:
                  case keyCode.RIGHT:
                    var next = highlightedItem.length == 0 ? _self.items.eq(0) : highlightedItem.nextAll('.ui-autocomplete-item:first');

                    if (next.length == 1) {
                      highlightedItem.removeClass('ui-state-highlight');
                      next.addClass('ui-state-highlight');

                      if (_self.cfg.itemtip) {
                        _self.showItemtip(next);
                      }

                      if (_self.cfg.scrollHeight) {
                        _self.alignScrollbar(next);
                      }
                    }

                    e.preventDefault();
                    break;

                  case keyCode.ENTER:
                  case keyCode.NUMPAD_ENTER:
                    highlightedItem.click();

                    e.preventDefault();
                    break;

                  case keyCode.ALT:
                  case 224:
                    break;

                  case keyCode.TAB:
                    highlightedItem.trigger('click');
                    _self.hide();
                    break;
                  }
                }

              });
            },

            bindDynamicEvents : function() {
              var _self = this;

              //visuals and click handler for items
              this.items.bind('mouseover', function() {
                var item = $(this);

                if (!item.hasClass('ui-state-highlight')) {
                  _self.items.filter('.ui-state-highlight').removeClass('ui-state-highlight');
                  item.addClass('ui-state-highlight');

                  if (_self.cfg.itemtip) {
                    _self.showItemtip(item);
                  }
                }
              }).bind(
                      'click',
                      function(event) {
                        var item = $(this), itemValue = item.attr('data-item-value');

                        if (_self.cfg.multiple) {
                          // built with attr()/text(), so quotes or markup in a value or label stay literal
                          var itemDisplay = $('<li class="ui-autocomplete-token ui-state-active ui-corner-all ui-helper-hidden"></li>')
                                  .attr('data-token-value', itemValue);
                          itemDisplay.append('<span class="ui-autocomplete-token-icon ui-icon ui-icon-close"></span>');
                          itemDisplay.append($('<span class="ui-autocomplete-token-label"></span>').text(item.attr('data-item-label')));

                          _self.inputContainer.before(itemDisplay);
                          _self.multiItemContainer.children('.ui-helper-hidden').fadeIn();
                          _self.input.val('').focus();

                          var option = $('<option></option>').val(itemValue);
                          _self.hinput.append(option);
                          option.prop('selected', true);
                        } else {
                          _self.input.val(item.attr('data-item-label')).focus();

                          if (_self.cfg.pojo) {
                            _self.hinput.val(itemValue);
                          }
                        }

                        _self.invokeItemSelectBehavior(event, itemValue);

                        _self.hide();
                      });
            },

            showItemtip : function(item) {
              var content = item.is('li') ? item.next('.ui-autocomplete-itemtip-content') : item.children('td:last');

              this.itemtip.html(content.html()).css({
                  'left' : '',
                  'top' : '',
                  'z-index' : ++PrimeFaces.zindex,
                  'width' : content.outerWidth()
              }).position({
                  my : 'left top',
                  at : 'right bottom',
                  of : item
              }).show();
            },

            search : function(query) {
              if (!this.active) {
                return;
              }

              var _self = this;

              //start callback
              if (this.cfg.onstart) {
                this.cfg.onstart.call(this, query);
              }

              if (this.cfg.itemtip) {
                this.itemtip.hide();
              }

              var options = {
                  source : this.id,
                  update : this.id,
                  formId : this.cfg.formId,
                  onsuccess : function(responseXML) {
                    var xmlDoc = $(responseXML.documentElement), updates = xmlDoc.find("update");

                    for ( var i = 0; i < updates.length; i++) {
                      var update = updates.eq(i), id = update.attr('id'), data = update.text();

                      if (id == _self.id) {
                        _self.panel.html(data);
                        _self.items = _self.panel.find('.ui-autocomplete-item');

                        _self.bindDynamicEvents();

                        if (_self.items.length > 0) {
                          var firstItem = _self.items.eq(0);

                          //highlight first item
                          firstItem.addClass('ui-state-highlight');

                          //highlight query string
                          if (_self.panel.children().is('ul')) {
                            _self.items
                                    .each(function() {
                                      var item = $(this), text = item.text(), re = new RegExp(PrimeFaces.escapeRegExp(query), 'gi'), highlighedText = text
                                              .replace(re, '<span class="ui-autocomplete-query">$&</span>');

                                      item.html(highlighedText);
                                    });
                          }

                          if (_self.cfg.forceSelection) {
                            _self.cachedResults = [];
                            _self.items.each(function(i, item) {
                              _self.cachedResults.push($(item).attr('data-item-label'));
                            });
                          }

                          //adjust height
                          if (_self.cfg.scrollHeight && _self.panel.height() > _self.cfg.scrollHeight) {
                            _self.panel.height(_self.cfg.scrollHeight);
                          }

                          if (_self.panel.is(':hidden')) {
                            _self.show();
                          } else {
                            _self.alignPanel(); //with new items
                          }

                          //show itemtip if defined
                          if (_self.cfg.itemtip && firstItem.length == 1) {
                            _self.showItemtip(firstItem);
                          }
                        } else {
                          _self.panel.hide();
                        }
                      } else {
                        PrimeFaces.ajax.AjaxUtils.updateElement.call(this, id, data);
                      }
                    }

                    PrimeFaces.ajax.AjaxUtils.handleResponse.call(this, xmlDoc);

                    return true;
                  }
              };

              //complete callback
              if (this.cfg.oncomplete) {
                options.oncomplete = this.cfg.oncomplete;
              }

              //process
              options.process = this.cfg.process ? this.id + ' ' + this.cfg.process : this.id;

              if (this.cfg.global === false) {
                options.global = false;
              }

              options.params = [ {
                  name : this.id + '_query',
                  value : query
              } ];

              PrimeFaces.ajax.AjaxRequest(options);
            },

            show : function() {
              this.alignPanel();

              if (this.cfg.effect)
                this.panel.show(this.cfg.effect, {}, this.cfg.effectDuration);
              else
                this.panel.show();
            },

            hide : function() {
              this.panel.hide();

              if (this.cfg.itemtip) {
                this.itemtip.hide();
              }
            },

            invokeItemSelectBehavior : function(event, itemValue) {
              if (this.cfg.behaviors) {
                var itemSelectBehavior = this.cfg.behaviors['itemSelect'];

                if (itemSelectBehavior) {
                  var ext = {
                    params : [ {
                        name : this.id + '_itemSelect',
                        value : itemValue
                    } ]
                  };

                  itemSelectBehavior.call(this, event, ext);
                }
              }
            },

            invokeItemUnselectBehavior : function(event, itemValue) {
              if (this.cfg.behaviors) {
                var itemUnselectBehavior = this.cfg.behaviors['itemUnselect'];

                if (itemUnselectBehavior) {
                  var ext = {
                    params : [ {
                        name : this.id + '_itemUnselect',
                        value : itemValue
                    } ]
                  };

                  itemUnselectBehavior.call(this, event, ext);
                }
              }
            },

            removeItem : function(event, item) {
              var itemValue = item.attr('data-token-value'), _self = this;

              //remove from options
              this.hinput.children('option').filter(function() {
                return this.value === itemValue;
              }).remove();

              //remove from items
              item.fadeOut('fast', function() {
                var token = $(this);

                token.remove();

                _self.invokeItemUnselectBehavior(event, itemValue);
              });
            },

            setupForceSelection : function() {
              this.cachedResults = [ this.input.val() ];
              var _self = this;

              this.input.blur(function() {
                var value = $(this).val(), valid = false;

                for ( var i = 0; i < _self.cachedResults.length; i++) {
                  if (_self.cachedResults[i] == value) {
                    valid = true;
                    break;
                  }
                }

                if (!valid) {
                  _self.input.val('');
                  _self.hinput.val('');
                }
              });
            },

            disable : function() {
              this.disabled = true;
              this.input.addClass('ui-state-disabled').attr('disabled', 'disabled');
            },

            enable : function() {
              this.disabled = false;
              this.input.removeClass('ui-state-disabled').removeAttr('disabled');
            },

            close : function() {
              this.hide();
            },

            deactivate : function() {
              this.active = false;
            },

            activate : function() {
              this.active = true;
            },

            alignScrollbar : function(item) {
              var relativeTop = item.offset().top - this.items.eq(0).offset().top, visibleTop = relativeTop + item.height(), scrollTop = this.panel
                      .scrollTop(), scrollBottom = scrollTop + this.cfg.scrollHeight, viewportCapacity = parseInt(this.cfg.scrollHeight
                      / item.outerHeight(true));

              //scroll up
              if (visibleTop < scrollTop) {
                this.panel.scrollTop(relativeTop);
              }
              //scroll down
              else if (visibleTop > scrollBottom) {
                var viewportTopitem = this.items.eq(item.index() - viewportCapacity + 1);

                this.panel.scrollTop(viewportTopitem.offset().top - this.items.eq(0).offset().top);
              }
            },

            alignPanel : function() {
              var fixedPosition = this.panel.css('position') == 'fixed', win = $(window), positionOffset = fixedPosition ? '-' + win.scrollLeft() + ' -'
                      + win.scrollTop() : null, panelWidth = null;

              if (this.cfg.multiple) {
                panelWidth = this.multiItemContainer.innerWidth() - (this.input.position().left - this.multiItemContainer.position().left);
              } else {
                panelWidth = this.input.innerWidth();
              }

              this.panel.css({
                  'left' : '',
                  'top' : '',
                  'width' : panelWidth,
                  'z-index' : ++PrimeFaces.zindex
              }).position({
                  my : 'left top',
                  at : 'left bottom',
                  of : this.input,
                  offset : positionOffset
              });
            }

        });

PrimeFaces.widget.AutoComplete.prototype.getValue = function() {
  return this.input.val();
}

PrimeFaces.widget.AutoComplete.prototype.setValue = function(value) {
  var _self = this;

  _self.input.val(value);
  _self.hinput.val(value);
  if (_self.cfg.forceSelection) {

    var valid = false;

    for ( var i = 0; i < _self.cachedResults.length; i++) {
      if (_self.cachedResults[i] == value) {
        valid = true;
        break;
      }
    }

    if (!valid) {
      _self.input.val('');
      _self.hinput.val('');
    }
  }

}

if (PrimeFaces.widget.Schedule) {
	PrimeFaces.widget.Schedule.prototype.configureLocale = function() {
		var lang = PrimeFaces.locales[this.cfg.locale];
	
		this.cfg.weekNumbers = true;
		this.cfg.weekNumberCalculation = 'iso';
		this.cfg.weekNumberTitle = 'Week ';
		this.cfg.firstDay = 1; //force weeks starting on Monday
		if (lang) {
			//this.cfg.firstDay = lang.firstDay;
			this.cfg.monthNames = lang.monthNames;
			this.cfg.monthNamesShort = lang.monthNamesShort;
			this.cfg.dayNames = lang.dayNames;
			this.cfg.dayNamesShort = lang.dayNamesShort;
			this.cfg.buttonText = {
			    today : lang.currentText,
			    month : lang.month,
			    week : lang.week,
			    day : lang.day
			};
			this.cfg.allDayText = lang.allDayText;
			this.cfg.weekNumberTitle = lang.calendarWeekText;
		}
	
	};
}

/**
 * PrimeFaces FileUpload Widget
 */
PrimeFaces.widget.FileUpload = PrimeFaces.widget.BaseWidget.extend({
    
    init: function(cfg) {
        this._super(cfg);
        
        this.form = this.jq.parents('form:first');
        this.buttonBar = this.jq.children('.fileupload-buttonbar');
        this.uploadContent = this.jq.children('.fileupload-content');

        var _self = this;

        //upload template
        this.cfg.uploadTemplate = '<tr class="template-upload{{if error}} ui-state-error{{/if}}">' + 
                                '<td class="preview"></td>' +
                                '<td class="name">$' + '{name}</td>' +
                                '<td class="size">$' + '{sizef}</td>' + 
                                '{{if error}}' + 
                                '<td class="error" colspan="2">' + 
                                        '{{if error === "maxFileSize"}}' + this.getMessage(this.cfg.invalidSizeMessage, this.INVALID_SIZE_MESSAGE) +
                                        '{{else error === "minFileSize"}}'+ this.getMessage(this.cfg.invalidSizeMessage, this.INVALID_SIZE_MESSAGE)  +
                                        '{{else error === "acceptFileTypes"}}'+ this.getMessage(this.cfg.invalidFileMessage, this.INVALID_FILE_MESSAGE)  +
                                        '{{else error === "maxNumberOfFiles"}}' + this.getMessage(this.cfg.fileLimitMessage, this.FILE_LIMIT_MESSAGE) +
                                        '{{else}}$' + '{error}' +
                                        '{{/if}}' +
                                '</td>' +
                                '{{else}}' +
                                '<td class="progress"><div></div></td>' +
                                '<td class="start"><button class="ui-button ui-widget ui-state-default ui-corner-all ui-button-icon-only">' +
                                '<span class="ui-button-icon-left ui-icon ui-icon ui-icon-arrowreturnthick-1-n"></span>' +
                                '<span class="ui-button-text">ui-button</span></button></td>' +
                                '<td class="cancel"><button class="ui-button ui-widget ui-state-default ui-corner-all ui-button-icon-only">' +
                                '<span class="ui-button-icon-left ui-icon ui-icon ui-icon-cancel"></span>' +
                                '<span class="ui-button-text">ui-button</span></button></td>' +
                                '{{/if}}' +
                                '</tr>';

        //download template
        this.cfg.downloadTemplate = '';

        //config
        this.cfg.fileInput = $(PrimeFaces.escapeClientId(this.id + '_input'));
        this.cfg.paramName = this.id;
        this.cfg.sequentialUploads = true;
        this.cfg.dataType = 'xml';
        this.cfg.namespace = this.jqId;
        this.cfg.disabled = this.cfg.fileInput.is(':disabled');
        
        //url
        var encodedURLfield = this.form.children("input[name='javax.faces.encodedURL']");
        this.cfg.url = (encodedURLfield.length == 1) ? encodedURLfield.val() : this.form.attr('action'); 

        //iframe content parser
        $.ajaxSetup({
            converters: {
                'iframe xml': this.parseIFrameResponse
            }
        });

        //params
        this.cfg.formData = function() {
            return _self.createPostData();
        };

        //dragdrop
        this.cfg.dropZone = this.cfg.dnd && !this.cfg.disabled ? this.jq : null;

        //create widget
        //the jquery fileupload plugin is attached to the upload control itself, not to the form: its callbacks
        //render the upload rows (progress bar, invalid file type/size messages) and the progress bar into
        //$(this).find(...), which shows them in every upload control of the form otherwise. it also triggers
        //its fileupload* events on that element, so the start/done/stop handlers below no longer run once for
        //each upload control of the form.
        if(this.jq.data('fileupload')) {
            this.destroy();
        }

        this.jq.fileupload(this.cfg).bind('fileuploadstart', function(e, data) {
                                        if(_self.cfg.onstart) {
                                            _self.cfg.onstart.call(_self);
                                        }
                                    })
                                    .bind('fileuploaddone', function(e,data) {
                                        PrimeFaces.ajax.AjaxResponse(data.result);

                                    }).bind('fileuploadstop', function(e) {
                                        if(_self.cfg.oncomplete) {
                                            _self.cfg.oncomplete.call(_self);
                                        }
                                    });

        //disable buttonbar
        if(this.cfg.disabled) {
            this.disable();
        }

        //show the UI
        this.jq.show()

        //bind events
        PrimeFaces.skinButton(this.buttonBar.children('.ui-button'));

        this.buttonBar.children('.start.ui-button').click(function(e) {
            _self.uploadContent.find('.start button').click();
        });

        this.buttonBar.children('.cancel.ui-button').click(function(e) {
            _self.uploadContent.find('.cancel button').click();
        });
    },
    
    parseIFrameResponse: function(iframe) {
        var response = iframe.contents(),
        responseText = null;

        //Somehow firefox, opera, ie9 ignores xml root element so we add it ourselves
        if($.browser.mozilla||$.browser.opera||($.browser.msie&&$.browser.version=='9.0')) {
            responseText = '<?xml version="1.0" encoding="UTF-8"?><partial-response><changes>';
            response.find('update').each(function(i, item) {
                var update = $(item),
                id = update.attr('id'),
                content = '<![CDATA[' + update.text() + ']]>';

                responseText += '<update id="' + id + '">' + content + '</update>';
            });
            responseText += '</changes></partial-response>';
        } 
        //IE
        else {
            responseText = $.trim(iframe.contents().text().replace(/(> -)|(>-)/g,'>'));
        }

        return $.parseXML(responseText);
    },
    
    createPostData: function() {
        var process = this.cfg.process ? this.id + ' ' + this.cfg.process : this.id,
        params = this.form.serializeArray();

        params.push({name: PrimeFaces.PARTIAL_REQUEST_PARAM, value: 'true'});
        params.push({name: PrimeFaces.PARTIAL_PROCESS_PARAM, value: process});
        params.push({name: PrimeFaces.PARTIAL_SOURCE_PARAM, value: this.id});

        if(this.cfg.update) {
            params.push({name: PrimeFaces.PARTIAL_UPDATE_PARAM, value: this.cfg.update});
        }

        return params;
    },
    
    getMessage: function(customMsg, defaultMsg) {
        return customMsg || defaultMsg; 
    },
    
    destroy: function() {
        this.jq.fileupload('destroy');
    },
    
    disable: function() {
        this.jq.children('.fileupload-buttonbar').find('.ui-button')
                            .addClass('ui-state-disabled')
                            .unbind()
                            .bind('click', function(e) {e.preventDefault();});

        this.cfg.fileInput.css('cursor', 'auto');
    },
    
    INVALID_SIZE_MESSAGE: 'Invalid file size.',
    
    INVALID_FILE_MESSAGE: 'Invalid file type.',
    
    FILE_LIMIT_MESSAGE: 'Max number of files exceeded.'
    
});


PrimeFaces.widget.LineChart = PrimeFaces.widget.BaseWidget.extend({

    init : function(cfg) {
      this._super(cfg);

      this.jqpId = this.id.replace(/:/g, "\\:");
      this.cfg.seriesDefaults = {};
      var _self = this;
      this.cfg.seriesColors = $.map(this.cfg.seriesColors,function(val, i) {
    	  return $.jqplot.normalize2rgb(val,0.5); 
      });

      //axes
      this.cfg.axes = this.cfg.axes || {};
      this.cfg.axes.xaxis = this.cfg.axes.xaxis || {};
      this.cfg.axes.yaxis = this.cfg.axes.yaxis || {};

      this.cfg.axes.xaxis.min = this.cfg.minX;
      this.cfg.axes.xaxis.max = this.cfg.maxX;

      this.cfg.axes.yaxis.min = this.cfg.minY;
      this.cfg.axes.yaxis.max = this.cfg.maxY;

      if (this.cfg.categories) {
        this.cfg.axes.xaxis.renderer = $.jqplot.CategoryAxisRenderer;
        this.cfg.axes.xaxis.ticks = this.cfg.categories;
      }

      this.cfg.legend.placement = "outsideGrid";

      this.cfg.axes.xaxis.renderer = $.jqplot.DateAxisRenderer;

      this.cfg.axes.xaxis.tickRenderer = $.jqplot.CanvasAxisTickRenderer;
      this.cfg.axes.xaxis.tickOptions = {
          angle : -30,
          // style classes of the chart choose the tick formats (the component has no attributes for them)
          formatString : this.jq.hasClass('ctsms-chart-time') ? '%H:%M' : (this.jq.hasClass('ctsms-chart-datetime') ? JQPLOT_DATE_PATTERN + ' %H:%M' : JQPLOT_DATE_PATTERN),
      };
      this.cfg.axes.yaxis.tickRenderer = $.jqplot.CanvasAxisTickRenderer;
      this.cfg.axes.yaxis.tickOptions = {
        formatString : this.jq.hasClass('ctsms-chart-decimal') ? '%.1f' : '%d',
      };

      if (this.cfg.breakOnNull) {
        this.seriesDefaults.breakOnNull = true;
      }

      if (this.cfg.fillToZero) {
        this.cfg.seriesDefaults.fillToZero = true;
        this.cfg.seriesDefaults.fill = true;
      } else if (this.cfg.fill) {
        this.cfg.seriesDefaults.fill = true;
      }

      this.cfg.highlighter = {
          show : true,
          formatString : '%s, %s',
          showTooltip : true
      };

      if (this.jq.is(':visible')) {
        this.draw();
      } else {
        var hiddenParent = this.jq.parents('.ui-hidden-container:first'), hiddenParentWidget = hiddenParent.data('widget');

        if (hiddenParentWidget) {
          hiddenParentWidget.addOnshowHandler(function() {
            return _self.draw();
          });
        }
      }
    },

    draw : function() {
      if (this.jq.is(':visible')) {
        //events
        PrimeFaces.widget.ChartUtils.bindItemSelectListener(this);

        //render chart
        this.plot = $.jqplot(this.jqpId, this.cfg.data, this.cfg);

        return true;
      } else {
        return false;
      }
    }

});

PrimeFaces.widget.DonutChart = PrimeFaces.widget.BaseWidget.extend({
    
    init: function(cfg) {
        this._super(cfg);
        
        this.jqpId = this.id.replace(/:/g,"\\:");
        var _self = this;

        //renderer options
        var rendererCfg = {
            diameter : this.cfg.diameter,
            sliceMargin : this.cfg.sliceMargin,
            fill: this.cfg.fill,
            shadow : this.cfg.shadow,
            showDataLabels : this.cfg.showDataLabels,
            dataLabels : this.cfg.dataFormat || "percent",
            maxLegendItems: 60,
            maxLegendColumns: 4
        }

        //renderer configuration
        this.cfg.seriesDefaults = {
            renderer: $.jqplot.DonutRenderer,
            rendererOptions: rendererCfg
        };

        this.cfg.highlighter = {show:false}; //default highlighter 

        if(this.jq.is(':visible')) {
            this.draw();
        } 
        else {
            var hiddenParent = this.jq.parents('.ui-hidden-container:first'),
            hiddenParentWidget = hiddenParent.data('widget');

            if(hiddenParentWidget) {
                hiddenParentWidget.addOnshowHandler(function() {
                    return _self.draw();
                });
            }
        }
    },
    
    draw: function(){
        if(this.jq.is(':visible')) {
            //events
            PrimeFaces.widget.ChartUtils.bindItemSelectListener(this);

            //highlighter
            PrimeFaces.widget.ChartUtils.bindHighlighter(this);

            //render chart
            this.plot = $.jqplot(this.jqpId, this.cfg.data, this.cfg);

            return true;
        } 
        else {
            return false;
        }
    }
    
});

/**
 * PrimeFaces ProgressBar widget
 */
PrimeFaces.widget.ProgressBar = PrimeFaces.widget.BaseWidget.extend({

    init: function(cfg) {
        this._super(cfg);

        this.jqValue = this.jq.children('.ui-progressbar-value');
        this.jqLabel = this.jq.children('.ui-progressbar-label');
        this.value = 0;

        if(this.cfg.ajax) {
            this.cfg.formId = this.jq.parents('form:first').attr('id');
        }

        this.enableARIA();

        this.setValue(this.cfg.value);
    },

    setValue: function(value) {
        if(value >= 0 && value<=100) {
            if(value == 0) {
                this.jqValue.hide().css('width', '0%').removeClass('ui-corner-right');

                this.jqLabel.hide();
            }
            else {
                this.jqValue.show().animate({
                    'width': value + '%'
                }, 500, 'easeInOutCirc');

                if(this.cfg.labelTemplate) {
                    var formattedLabel = this.cfg.labelTemplate.replace(/{value}/gi, value);

                    this.jqLabel.html(formattedLabel).show();
                }
            }

            this.value = value;
            this.jq.attr('aria-valuenow', value);
        }
    },

    getValue: function() {
        return this.value;
    },

    start: function() {
        var _self = this;

        if(this.cfg.ajax) {

            this.progressPoll = setInterval(function() {
                var options = {
                    source: _self.id,
                    process: _self.id,
                    formId: _self.cfg._formId,
                    async: true,
                    oncomplete: function(xhr, status, args) {
                        var value = args[_self.id + '_value'];
                        _self.setValue(value);

                        //trigger complete listener
                        if(value === 100) {
                            _self.fireCompleteEvent();
                        }
                    }
                };

                PrimeFaces.ajax.AjaxRequest(options);

            }, this.cfg.interval);
        }
    },

    fireCompleteEvent: function() {
        clearInterval(this.progressPoll);

        if(this.cfg.behaviors) {
            var completeBehavior = this.cfg.behaviors['complete'];

            if(completeBehavior) {
                completeBehavior.call(this);
            }
        }
    },

    cancel: function() {
        clearInterval(this.progressPoll);
        this.setValue(0);
    },

    enableARIA: function() {
        this.jq.attr('role', 'progressbar')
                .attr('aria-valuemin', 0)
                .attr('aria-valuenow', 0)
                .attr('aria-valuemax', 100);
    }

});

PrimeFaces.widget.Password.prototype.getValue = function() {
  return this.jq.val();
}

PrimeFaces.widget.Password.prototype.setValue = function(value) {
  this.jq.val(value);
}

// PrimeFaces 3.3 scores length, digits, a-zA-Z and a fixed symbol set. The change-password
// page sets window.ctsmsPasswordPolicy so the meter follows PasswordPolicy.checkStrength instead.
// Bands stay those of the widget keyup handler: <30 weak, <80 good, otherwise strong.
PrimeFaces.widget.Password.prototype.testStrength = (function(originalTestStrength) {
	function countChars(password, chars) {
		var count = 0;
		if (!chars) {
			return count;
		}
		for (var i = 0; i < password.length; i++) {
			if (chars.indexOf(password.charAt(i)) >= 0) {
				count++;
			}
		}
		return count;
	}

	return function(password) {
		var policy = window.ctsmsPasswordPolicy;
		if (!policy || !policy.classes || policy.classes.length === 0) {
			return originalTestStrength.call(this, password);
		}
		var length = password.length;
		var minLength = policy.minLength || 0;
		var maxLength = policy.maxLength || 0;
		var classes = policy.classes;
		var allowed = {};
		var i;
		var c;
		for (i = 0; i < classes.length; i++) {
			var chars = classes[i].chars || "";
			for (c = 0; c < chars.length; c++) {
				allowed[chars.charAt(c)] = true;
			}
		}
		var illegal = false;
		for (i = 0; i < length; i++) {
			if (!allowed[password.charAt(i)]) {
				illegal = true;
				break;
			}
		}
		var tooLong = maxLength > 0 && length > maxLength;
		var lengthOk = length >= minLength && !tooLong;
		var required = 0;
		var met = 0;
		for (i = 0; i < classes.length; i++) {
			var min = classes[i].min || 0;
			if (min > 0) {
				required++;
				if (countChars(password, classes[i].chars) >= min) {
					met++;
				}
			}
		}
		if (lengthOk && !illegal && met === required) {
			var span = Math.max(1, maxLength - minLength);
			var extra = maxLength > minLength ? (length - minLength) / span : 1;
			if (extra < 0) {
				extra = 0;
			} else if (extra > 1) {
				extra = 1;
			}
			return 80 + extra * 20;
		}
		if (!lengthOk || illegal) {
			var progress = minLength > 0 ? Math.min(1, length / minLength) : 0;
			return progress * 29;
		}
		var fractionSum = 0;
		for (i = 0; i < classes.length; i++) {
			var minimum = classes[i].min || 0;
			if (minimum > 0) {
				fractionSum += Math.min(1, countChars(password, classes[i].chars) / minimum);
			}
		}
		var fraction = required > 0 ? fractionSum / required : 0;
		return 30 + fraction * 49;
	};
})(PrimeFaces.widget.Password.prototype.testStrength);

if (typeof links !== 'undefined') {
  links.Timeline.prototype.applyRange = function (start, end, zoomAroundDate) {
      // calculate new start and end value
      var startValue = start.valueOf(); // number
      var endValue = end.valueOf();     // number
      var interval = (endValue - startValue);

      // determine maximum and minimum interval
      var options = this.options;
      var year = 1000 * 60 * 60 * 24 * 365;
      var zoomMin = Number(options.zoomMin) || 10;
      if (zoomMin < 10) {
          zoomMin = 10;
      }
      var zoomMax = Number(options.zoomMax) || 10000 * year;
      if (zoomMax > 10000 * year) {
          zoomMax = 10000 * year;
      }
      if (zoomMax < zoomMin) {
          zoomMax = zoomMin;
      }

      // determine min and max date value
      var min = options.min ? options.min.valueOf() : undefined; // number
      var max = options.max ? options.max.valueOf() : undefined; // number
      if (min != undefined && max != undefined) {
          if (min >= max) {
              // empty range
              var day = 1000 * 60 * 60 * 24;
              max = min + day;
          }
          if (zoomMax > (max - min)) {
              zoomMax = (max - min);
          }
          if (zoomMin > (max - min)) {
              zoomMin = (max - min);
          }
      }

      // prevent empty interval
      if (startValue >= endValue) {
          endValue += 1000 * 60 * 60 * 24;
      }

      // prevent too small scale
      // TODO: IE has problems with milliseconds
      if (interval < zoomMin) {
          var diff = (zoomMin - interval);
          var f = zoomAroundDate ? (zoomAroundDate.valueOf() - startValue) / interval : 0.5;
          startValue -= Math.round(diff * f);
          endValue   += Math.round(diff * (1 - f));
      }

      // prevent too large scale
      if (interval > zoomMax) {
          var diff = (interval - zoomMax);
          var f = zoomAroundDate ? (zoomAroundDate.valueOf() - startValue) / interval : 0.5;
          startValue += Math.round(diff * f);
          endValue   -= Math.round(diff * (1 - f));
      }

      // prevent to small start date
      if (min != undefined) {
          var diff = (startValue - min);
          if (diff < 0) {
              startValue -= diff;
              endValue -= diff;
          }
      }

      // prevent to large end date
      if (max != undefined) {
          var diff = (max - endValue);
          if (diff < 0) {
              startValue += diff;
              endValue += diff;
          }
      }

      this.oldStart = this.start;
    this.oldEnd = this.end;
      // apply new dates
      this.start = new Date(startValue);
      this.end = new Date(endValue);
  };

  links.Timeline.prototype.getVisibleChartRange = function() {
      return {
          'extended': this.oldStart == null || this.oldEnd == null || this.oldStart.valueOf() > this.start.valueOf() || this.end.valueOf() > this.oldEnd.valueOf(),
          'start': new Date(this.start.valueOf()),
          'end': new Date(this.end.valueOf())
      };
  };
}


/*
 * PrimeFaces SplitButton Widget
 */
PrimeFaces.widget.SplitButton = PrimeFaces.widget.BaseWidget.extend({

    init: function(cfg) {
        this._super(cfg);

        this.button = $(this.jqId + '_button');
        this.menuButton = $(this.jqId + '_menuButton');
        this.menu = $(this.jqId + '_menu');
        this.menuitems = this.menu.find('.ui-menuitem:not(.ui-state-disabled)');
        this.cfg.disabled = this.button.is(':disabled');

        if(!this.cfg.disabled) {
            this.cfg.position = {
                my: 'left top'
                ,at: 'left bottom'
                ,of: this.button
            };

            this.menu.appendTo(document.body);

            this.bindEvents();

            this.setupDialogSupport();
        }

        //pfs metadata
        this.button.data(PrimeFaces.CLIENT_ID_DATA, this.id);
        this.menuButton.data(PrimeFaces.CLIENT_ID_DATA, this.id);
    },

    //override
    refresh: function(cfg) {
        //remove previous overlay
        $(document.body).children(PrimeFaces.escapeClientId(cfg.id + '_menu')).remove();

        this.init(cfg);
    },

    bindEvents: function() {
        var _self = this;

        PrimeFaces.skinButton(this.button).skinButton(this.menuButton);

        //mark button and descandants of button as a trigger for a primefaces overlay
        this.button.data('primefaces-overlay-target', true).find('*').data('primefaces-overlay-target', true);

        //toggle menu
        this.menuButton.click(function() {
            if(_self.menu.is(':hidden')) {
                _self.show();
            }
            else {
                _self.hide();
            }
        });

        //menuitem visuals
        this.menuitems.mouseover(function(e) {
            var menuitem = $(this),
            menuitemLink = menuitem.children('.ui-menuitem-link');

            if(!menuitemLink.hasClass('ui-state-disabled')) {
                menuitem.addClass('ui-state-hover');
            }
        }).mouseout(function(e) {
            $(this).removeClass('ui-state-hover');
        }).click(function() {
            _self.hide();
        });

        /**
        * handler for document mousedown to hide the overlay
        **/
        $(document.body).bind('mousedown.ui-menubutton', function (e) {
            //do nothing if hidden already
            if(_self.menu.is(":hidden")) {
                return;
            }

            //do nothing if mouse is on button
            var target = $(e.target);
            if(target.is(_self.button)||_self.button.has(target).length > 0) {
                return;
            }

            //hide overlay if mouse is outside of overlay except button
            var offset = _self.menu.offset();
            if(offset != null && (e.pageX < offset.left ||
                e.pageX > offset.left + _self.menu.width() ||
                e.pageY < offset.top ||
                e.pageY > offset.top + _self.menu.height())) {

                _self.button.removeClass('ui-state-focus ui-state-hover');
                _self.hide();
            }
        });

        //hide overlay on window resize
        var resizeNS = 'resize.' + this.id;
        $(window).unbind(resizeNS).bind(resizeNS, function() {
            if(_self.menu.is(':visible')) {
                _self.menu.hide();
            }
        });
    },

    setupDialogSupport: function() {
        var dialog = this.button.parents('.ui-dialog:first');

        if(dialog.length == 1) {
            this.menu.css('position', 'fixed');
        }
    },

    show: function() {
        this.alignPanel();

        this.menuButton.focus();

        this.menu.show();
    },

    hide: function() {
        this.menuButton.removeClass('ui-state-focus');

        this.menu.fadeOut('fast');
    },

    alignPanel: function() {
        var fixedPosition = this.menu.css('position') == 'fixed',
        win = $(window),
        positionOffset = fixedPosition ? '-' + win.scrollLeft() + ' -' + win.scrollTop() : null;

        this.cfg.position.offset = positionOffset;

        this.menu.css({left:'', top:'','z-index': ++PrimeFaces.zindex}).position(this.cfg.position);
    }

});


/*
 * PrimeFaces MenuButton Widget
 */
PrimeFaces.widget.MenuButton = PrimeFaces.widget.BaseWidget.extend({

    init: function(cfg) {
        this._super(cfg);

        this.menuId = this.jqId + '_menu';
        this.button = this.jq.children('button');
        this.menu = this.jq.children('.ui-menu');
        this.menuitems = this.jq.find('.ui-menuitem');
        this.cfg.disabled = this.button.is(':disabled');

        if(!this.cfg.disabled) {
            this.bindEvents();

            $(document.body).children(this.menuId).remove();
            this.menu.appendTo(document.body);

            //dialog support
            this.setupDialogSupport();
        }
    },

    bindEvents: function() {
        var _self = this;

        //button visuals
        this.button.mouseover(function(){
            if(!_self.button.hasClass('ui-state-focus')) {
                _self.button.addClass('ui-state-hover');
            }
        }).mouseout(function() {
            if(!_self.button.hasClass('ui-state-focus')) {
                _self.button.removeClass('ui-state-hover ui-state-active');
            }
        }).mousedown(function() {
            $(this).removeClass('ui-state-focus ui-state-hover').addClass('ui-state-active');
        }).mouseup(function() {
            var el = $(this);
            el.removeClass('ui-state-active')

            if(_self.menu.is(':visible')) {
                el.addClass('ui-state-hover');
                _self.hide();
            }
            else {
                el.addClass('ui-state-focus');
                _self.show();
            }
        }).focus(function() {
            $(this).addClass('ui-state-focus');
        }).blur(function() {
            $(this).removeClass('ui-state-focus');
        });

        //mark button and descandants of button as a trigger for a primefaces overlay
        this.button.data('primefaces-overlay-target', true).find('*').data('primefaces-overlay-target', true);

        //menuitem visuals
        this.menuitems.mouseover(function(e) {
            var element = $(this);
            if(!element.hasClass('ui-state-disabled')) {
                element.addClass('ui-state-hover');
            }
        }).mouseout(function(e) {
            $(this).removeClass('ui-state-hover');
        }).click(function() {
            _self.button.removeClass('ui-state-focus');
            _self.hide();
        });

        this.cfg.position = {
            my: 'left top'
            ,at: 'left bottom'
            ,of: this.button
        }

        /**
        * handler for document mousedown to hide the overlay
        **/
        $(document.body).bind('mousedown.ui-menubutton', function (e) {
            //do nothing if hidden already
            if(_self.menu.is(":hidden")) {
                return;
            }

            //do nothing if mouse is on button
            var target = $(e.target);
            if(target.is(_self.button)||_self.button.has(target).length > 0) {
                return;
            }

            //hide overlay if mouse is outside of overlay except button
            var offset = _self.menu.offset();
            if(offset != null && (e.pageX < offset.left ||
                e.pageX > offset.left + _self.menu.width() ||
                e.pageY < offset.top ||
                e.pageY > offset.top + _self.menu.height())) {

                _self.button.removeClass('ui-state-focus ui-state-hover');
                _self.hide();
            }
        });

        //hide overlay on window resize
        var resizeNS = 'resize.' + this.id;
        $(window).unbind(resizeNS).bind(resizeNS, function() {
            if(_self.menu.is(':visible')) {
                _self.menu.hide();
            }
        });

        //aria
        this.button.attr('role', 'button').attr('aria-disabled', this.button.is(':disabled'));
    },

    setupDialogSupport: function() {
        var dialog = this.button.parents('.ui-dialog:first');

        if(dialog.length == 1) {
            this.menu.css('position', 'fixed');
        }
    },

    show: function() {
        this.alignPanel();

        this.menu.show();
    },

    hide: function() {
        this.menu.fadeOut('fast');
    },

    alignPanel: function() {
        var fixedPosition = this.menu.css('position') == 'fixed',
        win = $(window),
        positionOffset = fixedPosition ? '-' + win.scrollLeft() + ' -' + win.scrollTop() : null;

        this.cfg.position.offset = positionOffset;

        this.menu.css({left:'', top:'','z-index': ++PrimeFaces.zindex}).position(this.cfg.position);
    }

});

PrimeFaces.widget.Paginator.prototype.setTotalRecords = function(value) {
    this.cfg.rowCount = value;
    this.cfg.pageCount = Math.ceil(value / this.cfg.rows)||1;
    //this.cfg.page = 0; causes jumping back to 1st page after updating a datatable..
    this.updateUI();
};

// The checkbox menu label is static; show the checked items instead
// (the label configured on the component when none is checked).
var ctsmsSelectCheckboxMenuInit = PrimeFaces.widget.SelectCheckboxMenu.prototype.init;
PrimeFaces.widget.SelectCheckboxMenu.prototype.init = function(cfg) {
  ctsmsSelectCheckboxMenuInit.apply(this, arguments);
  this.defaultLabel = this.label.text();
  this.updateLabel();
}

var ctsmsSelectCheckboxMenuCheck = PrimeFaces.widget.SelectCheckboxMenu.prototype.check;
PrimeFaces.widget.SelectCheckboxMenu.prototype.check = function(checkbox) {
  ctsmsSelectCheckboxMenuCheck.apply(this, arguments);
  this.updateLabel();
}

var ctsmsSelectCheckboxMenuUncheck = PrimeFaces.widget.SelectCheckboxMenu.prototype.uncheck;
PrimeFaces.widget.SelectCheckboxMenu.prototype.uncheck = function(checkbox) {
  ctsmsSelectCheckboxMenuUncheck.apply(this, arguments);
  this.updateLabel();
}

PrimeFaces.widget.SelectCheckboxMenu.prototype.updateLabel = function() {
  var names = [];
  this.inputs.filter(':checked').each(function() {
    names.push($(this).next().text());
  });
  var text = names.length > 0 ? names.join(', ') : this.defaultLabel;
  this.label.text(text);
  this.label.attr('title', names.length > 0 ? text : '');
}

// Dropdown column filters are rendered as plain selects (class ui-column-filter only): give them
// the classes of the text filters next to them (DataTable.COLUMN_INPUT_FILTER_CLASS), so they
// get the theme's input look, including its border colour from ui-state-default.
var ctsmsDataTableSetupFiltering = PrimeFaces.widget.DataTable.prototype.setupFiltering;
PrimeFaces.widget.DataTable.prototype.setupFiltering = function() {
  ctsmsDataTableSetupFiltering.apply(this, arguments);
  $(this.jqId + ' thead:first th.ui-filter-column .ui-dt-c select.ui-column-filter').each(function() {
    var select = $(this);
    select.addClass('ui-inputfield ui-inputtext ui-widget ui-state-default ui-corner-all');
    PrimeFaces.skinInput(select);
  });
}

// A filter request only replaces the table body. Primefaces 3.3.1 then sets the paginator's row count and
// its first page; the server keeps the page unless the filters changed (DataTable.setFilters), and tells
// which one it shows (DataTableRenderer.encodeEnd), so use that page. The row count in the table's header
// facet (.ctsms-datatable-row-count) is not part of the response either: set it from the same count.
// A copy of the original function with these two additions.
PrimeFaces.widget.DataTable.prototype.filter = function() {
  var options = {
      source: this.id,
      update: this.id,
      process: this.id,
      formId: this.cfg.formId
  };

  var _self = this;

  options.onsuccess = function(responseXML) {
    var xmlDoc = $(responseXML.documentElement),
    updates = xmlDoc.find("update");

    for (var i = 0; i < updates.length; i++) {
      var update = updates.eq(i),
      id = update.attr('id'),
      content = update.text();

      if (id == _self.id) {
        _self.tbody.html(content);
      } else {
        PrimeFaces.ajax.AjaxUtils.updateElement.call(this, id, content);
      }
    }

    PrimeFaces.ajax.AjaxUtils.handleResponse.call(this, xmlDoc);

    if (this.args.totalRecords !== undefined) {
      var paginator = _self.getPaginator();
      if (paginator) {
        paginator.cfg.page = this.args.page;
        paginator.setTotalRecords(this.args.totalRecords);
      }
      _self.jq.find('.ctsms-datatable-row-count').filter(function() {
        return $(this).closest('.ui-datatable')[0] === _self.jq[0];
      }).text(this.args.totalRecords);
    }

    return true;
  };

  options.params = [
    {name: this.id + '_filtering', value: true},
    {name: this.id + '_updateBody', value: true}
  ];

  if (this.hasBehavior('filter')) {
    var filterBehavior = this.cfg.behaviors['filter'];

    filterBehavior.call(this, {}, options);
  } else {
    PrimeFaces.ajax.AjaxRequest(options);
  }
}

// The row selection handlers are bound with a descendant selector (jqId + ' tbody.ui-datatable-data
// > tr.ui-widget-content'), which also matches the rows of a datatable in a row expansion and the
// row expansion itself: a click there selected the nested row and the expansion in this table too
// (several rows highlighted, a wrong selection). Only handle this table's own data rows.
PrimeFaces.widget.DataTable.prototype.ctsmsIsOwnDataRow = function(rowElement) {
  var row = $(rowElement);
  return !row.hasClass('ui-expanded-row-content') && row.closest('.ui-datatable')[0] === this.jq[0];
}

var ctsmsDataTableOnRowClick = PrimeFaces.widget.DataTable.prototype.onRowClick;
PrimeFaces.widget.DataTable.prototype.onRowClick = function(event, rowElement) {
  if (this.ctsmsIsOwnDataRow(rowElement)) {
    ctsmsDataTableOnRowClick.apply(this, arguments);
  }
}

var ctsmsDataTableOnRowDblclick = PrimeFaces.widget.DataTable.prototype.onRowDblclick;
PrimeFaces.widget.DataTable.prototype.onRowDblclick = function(event, rowElement) {
  if (this.ctsmsIsOwnDataRow(rowElement)) {
    ctsmsDataTableOnRowDblclick.apply(this, arguments);
  }
}

// The paginator's dropdowns (rows per page, jump to page) are plain selects: style them like the
// page buttons next to them.
var ctsmsPaginatorBindEvents = PrimeFaces.widget.Paginator.prototype.bindEvents;
PrimeFaces.widget.Paginator.prototype.bindEvents = function() {
  ctsmsPaginatorBindEvents.apply(this, arguments);
  this.rppSelect.add(this.jtpSelect).each(function() {
    var select = $(this);
    select.removeClass('ui-corner-left').addClass('ui-corner-all');
    PrimeFaces.skinInput(select);
  });
  this.alignSelectHeight();
}

// A native select is not exactly as high as the page buttons, and the difference depends on the
// theme font: use the buttons' height. Not visible yet (eg. in a hidden tab, or a row expansion,
// which is inserted hidden and faded in), retry on mouseenter: outerHeight() of a hidden element
// gives just its padding and border.
PrimeFaces.widget.Paginator.prototype.alignSelectHeight = function() {
  var paginator = this;
  var link = this.firstLink.first();
  if (link.is(':visible')) {
    this.rppSelect.add(this.jtpSelect).css({
      'box-sizing': 'border-box',
      'height': link.outerHeight() + 'px'
    });
  } else {
    this.jq.one('mouseenter', function() {
      paginator.alignSelectHeight();
    });
  }
}

// PrimeFaces Extensions 0.7 codeMirror (CodeMirror 2.34): CodeMirror.fromTextArea replaces the form's submit()
// method by a wrapper that saves the editor first and looks up textarea.form on each call. Once an ajax update
// replaces the textarea (e.g. the query agent's editor on a search page), the wrapper fails (textarea.form is
// null), so every non-ajax submit of the form, such as a job file download link, does nothing. The widget saves
// the editor into its textarea on each change, and CodeMirror also saves on the form's submit event, so the
// form keeps its own submit() method (what the later CodeMirror option leaveSubmitMethodAlone does).
if (typeof PrimeFacesExt !== 'undefined' && PrimeFacesExt.widget && PrimeFacesExt.widget.CodeMirror) {
  var ctsmsCodeMirrorInitialize = PrimeFacesExt.widget.CodeMirror.prototype.initialize;
  PrimeFacesExt.widget.CodeMirror.prototype.initialize = function() {
    ctsmsCodeMirrorInitialize.apply(this, arguments);
    var form = this.jq[0].form;
    if (form && Object.prototype.hasOwnProperty.call(form, 'submit')) {
      delete form.submit;
    }
  };
}

// As PrimeFaces, but the image span has an end tag: PrimeFaces writes it as '<span ... />' and relies on jQuery
// rewriting that to '<span ...></span>'. The patched jQuery (resources/primefaces/jquery/jquery.js) inserts html
// as it is (CVE-2020-11022), the message would then end up inside the image span.
PrimeFaces.widget.Growl.prototype.renderMessage = function(msg) {
  var markup = '<div class="ui-growl-item-container ui-state-highlight ui-corner-all ui-helper-hidden ui-shadow">';
  markup += '<div class="ui-growl-item">';
  markup += '<div class="ui-growl-icon-close ui-icon ui-icon-closethick" style="display:none"></div>';
  markup += '<span class="ui-growl-image ui-growl-image-' + msg.severity + '"></span>';
  markup += '<div class="ui-growl-message">';
  markup += '<span class="ui-growl-title"></span>';
  markup += '<p></p>';
  markup += '</div><div style="clear: both;"></div></div></div>';

  var message = $(markup), summaryEL = message.find('span.ui-growl-title'), detailEL = summaryEL.next();
  if (this.cfg.escape) {
    summaryEL.text(msg.summary);
    detailEL.text(msg.detail);
  } else {
    summaryEL.html(msg.summary);
    detailEL.html(msg.detail);
  }

  this.bindEvents(message);
  message.appendTo(this.jq).fadeIn();
}

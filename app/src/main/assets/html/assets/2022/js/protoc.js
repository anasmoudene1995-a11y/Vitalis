var checkBlockElement = function (selRange) {
  var selectionContents = selRange.cloneContents();
  var blockLevelElmtsRe =
    /^p|div|blockquote|ol|ul|li|dd|dl|hr|h1|h2|h3|h4|h5|h6|img|figure|figcaption$/i;
  var containsBlockElmt = false;

  for (var i = 0; i < selectionContents.childNodes.length; i++) {
    if (
      String(selectionContents.childNodes[i].nodeName).match(blockLevelElmtsRe)
    ) {
      containsBlockElmt = true;
      break;
    }
  }
  return containsBlockElmt;
};

var serializeSelection = function () {
  var selObj = rangy.getSelection();
  if (checkBlockElement(selObj.getRangeAt(0)) === false) {
    return rangy.serializeSelection(selObj, true);
  }
  return null;
};

var stylizeHighlightedString = function () {
  var range = window.getSelection().getRangeAt(0);
  var containsBlockElmt = checkBlockElement(range);

  if (!containsBlockElmt) {
    selectionContents = range.extractContents();
    var span = document.createElement("span");
    span.appendChild(selectionContents);
    span.setAttribute("class", "uiWebviewHighlight");
    range.insertNode(span);
  }
};

var isSelectionValid = function () {
  var selObj = rangy.getSelection();
  var returnedString = "Erreur au moment de l’analyse de la sélection.";
  if (typeof selObj === "undefined" || (selObj && selObj.rangeCount === 0)) {
    returnedString =
      "Sélectionnez une portion de texte puis appuyez de nouveau sur ce bouton.";
  }
  if (selObj && selObj.rangeCount) {
    var range = selObj.getRangeAt(0);
    var rangeStr = range.toString();
    if (range.startOffset === range.endOffset && rangeStr.length === 0) {
      // nothing selected
      returnedString =
        "Sélectionnez une portion de texte puis appuyez de nouveau sur ce bouton.";
    } else if (
      (range.startOffset === range.endOffset && rangeStr.length) ||
      checkBlockElement(range)
    ) {
      returnedString =
        "Ne sélectionnez qu’une portion du texte dans un paragraphe ou le point d’une énumération.";
    } else {
      returnedString = "YES";
    }
  }

  if (window.hasOwnProperty("JSInterface")) {
    // Android only
    window.JSInterface.isSelectionValidReturn(returnedString);
  }
  return returnedString;
};

var highlightSelection = function () {
  var selection = serializeSelection();
  stylizeHighlightedString();
  //document.getSelection().removeAllRanges(); // does nothing on UIWebView

  if (window.hasOwnProperty("JSInterface")) {
    // Android only
    window.JSInterface.highlightSelectionReturn(selection);
  }
  return selection;
};

var restoreHighlights = function (selectionsList) {
  var selections = selectionsList.split("|");
  for (var i = 0; i < selections.length; i++) {
    try {
      rangy.deserializeSelection(selections[i]);
      stylizeHighlightedString();
    } catch (err) {
      console.log("Error while deserializing selection: " + err);
    }
  }
};

var clearAllHighlight = function () {
  var elmtsList = document.getElementsByClassName("uiWebviewHighlight");
  for (var i = elmtsList.length - 1; i >= 0; i--) {
    elmtsList[i].className = "";
  }
};

var increaseTextSize = function () {
  if (document.body.style.fontSize === "") {
    document.body.style.fontSize = "13px";
  }
  document.body.style.fontSize =
    Math.round(parseInt(document.body.style.fontSize) * 1.1) + "px";
};

var decreaseTextSize = function () {
  if (document.body.style.fontSize === "") {
    document.body.style.fontSize = "13px";
  }
  document.body.style.fontSize =
    Math.round(parseInt(document.body.style.fontSize) / 1.1) + "px";
};

window.onload = function () {
  var aloneItems = document.querySelectorAll(
    "ul li:only-child[class^=warning-icon], ul li:only-child[class^=arrow], ul li:only-child[class^=dash]"
  );
  [].forEach.call(aloneItems, function (aloneItem) {
    aloneItem.parentNode.className = "icon-element";
  });

  if (
    document.body.className.indexOf("table") > -1 &&
    typeof jQuery === "function"
  ) {
    var cols = $("colgroup");
    $("td")
      .on("mouseover", function () {
        var i = $(this).prevAll("th, td").length;
        $(this).parent().addClass("highlight");
        $(cols[i]).addClass("highlight");
      })
      .on("mouseout", function () {
        var i = $(this).prevAll("th, td").length;
        $(this).parent().removeClass("highlight");
        $(cols[i]).removeClass("highlight");
      });
    $("thead th")
      .on("mouseover", function () {
        var i = 0;
        $(this)
          .prevAll("th")
          .each(function () {
            if (parseInt($(this).prop("colspan")) > 1) {
              i += parseInt($(this).prop("colspan"));
            } else {
              i++;
            }
          });
        for (var j = i; j < i + parseInt($(this).prop("colspan")); j++) {
          $(cols[j]).addClass("highlight");
        }
      })
      .on("mouseout", function () {
        var i = 0;
        $(this)
          .prevAll("th")
          .each(function () {
            if (parseInt($(this).prop("colspan")) > 0) {
              i += parseInt($(this).prop("colspan"));
            } else {
              i++;
            }
          });
        for (var j = i; j < i + parseInt($(this).prop("colspan")); j++) {
          $(cols[j]).removeClass("highlight");
        }
      });
    $("tbody th")
      .on("mouseover", function () {
        if ($(this).parent().prevAll("tr").length < 2) {
          var i = 0;
          $(this)
            .prevAll("th")
            .each(function () {
              if (parseInt($(this).prop("colspan")) > 1) {
                i += parseInt($(this).prop("colspan"));
              } else {
                i++;
              }
            });
          for (var j = i; j < i + parseInt($(this).prop("colspan")); j++) {
            $(cols[j]).addClass("highlight");
          }
          $(this).parent().addClass("highlight");
        } else if ($(this).prevAll("th").length === 0) {
          $(this).parent().addClass("highlight");
        }
      })
      .on("mouseout", function () {
        if ($(this).parent().prevAll("tr").length < 2) {
          var i = 0;
          $(this)
            .prevAll("th")
            .each(function () {
              if (parseInt($(this).prop("colspan")) > 1) {
                i += parseInt($(this).prop("colspan"));
              } else {
                i++;
              }
            });
          for (var j = i; j < i + parseInt($(this).prop("colspan")); j++) {
            $(cols[j]).removeClass("highlight");
          }
          $(this).parent().removeClass("highlight");
        } else if ($(this).prevAll("th").length === 0) {
          $(this).parent().removeClass("highlight");
        }
      });
  }
};

package org.phoenixctms.ctsms.query.parser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.phoenixctms.ctsms.compare.VOPositionComparator;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CriterionSyntaxParser extends CriterionParser {

	// log4j.logger.org.phoenixctms.ctsms.query.parser=DEBUG in ctsms-logging.properties:
	private final static Logger logger = LoggerFactory.getLogger(CriterionSyntaxParser.class);
	private final static boolean RESOLVE_CRITERION_VALUES = true;

	public CriterionSyntaxParser() {
		super();
	}

	public String parseCriterions(ArrayList<CriterionInstantVO> sortedCriterions, boolean prettyPrint, boolean obfuscateCriterions) throws SyntaxException, ServiceException {
		ArrayList<CriterionInstantVO> tokens = unFoldTokens(sortedCriterions);
		String infixStyleExpression;
		if (prettyPrint) {
			infixStyleExpression = getInfixStyleExpressionPrettyString(tokens, getPositionDigits(tokens), RESOLVE_CRITERION_VALUES, obfuscateCriterions);
		} else {
			infixStyleExpression = getInfixStyleExpressionString(tokens, obfuscateCriterions);
		}
		if (logger.isDebugEnabled()) {
			logger.debug("criterions infix expression: {}", infixStyleExpression);
		}
		try {
			checkSyntax(tokens);
			ArrayList<CriterionInstantVO> RPNTokens = infixToRPN(tokens);
			if (logger.isDebugEnabled()) {
				logger.debug("criterions RPN:\n{}", getRPNStyleExpressionString(RPNTokens, obfuscateCriterions));
			}
			if (RPNTokens.size() > 0) {
				RPNEval(RPNTokens, null);
				logger.debug("OK");
			} else {
				logger.debug("empty expression");
			}
		} catch (SyntaxException e) {
			if (logger.isDebugEnabled()) {
				StringBuilder message = new StringBuilder(e.getError().toString());
				message.append(" ERROR");
				CriterionInstantVO criterion = (CriterionInstantVO) e.getToken();
				if (criterion != null) {
					message.append(": ");
					message.append(tokenToString(criterion, obfuscateCriterions));
				}
				logger.debug(message.toString());
			}
			throw e;
		}
		return infixStyleExpression;
	}

	public String formatCriterionText(ArrayList<CriterionInstantVO> criterions, boolean json) throws ServiceException {
		ArrayList<CriterionInstantVO> present = new ArrayList<CriterionInstantVO>();
		if (criterions != null) {
			for (int i = 0; i < criterions.size(); i++) {
				CriterionInstantVO criterion = criterions.get(i);
				if (criterion == null || (criterion.getTieId() == null && criterion.getPropertyId() == null)) {
					continue;
				}
				present.add(criterion);
			}
		}
		if (present.isEmpty()) {
			return "";
		}
		Collections.sort(present, new VOPositionComparator(false));
		if (json) {
			return CriterionText.toJson(this, present);
		}
		ArrayList<CriterionInstantVO> tokens = unFoldTokens(present);
		return getInfixStyleExpressionPrettyString(tokens, getPositionDigits(tokens), true, false, true);
	}

	public ArrayList<CriterionInVO> parseCriterionText(DBModule module, String text, Integer maxCriterions) throws ServiceException {
		return CriterionText.parse(this, module, text, maxCriterions);
	}

	/**
	 * @param lines receives the line each criterion of an expression starts on. Stays empty for JSON.
	 */
	public ArrayList<CriterionInVO> parseCriterionText(DBModule module, String text, Integer maxCriterions, List<Integer> lines) throws ServiceException {
		return CriterionText.parse(this, module, text, maxCriterions, lines);
	}
}

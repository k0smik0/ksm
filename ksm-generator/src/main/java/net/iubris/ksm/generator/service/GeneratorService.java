package net.iubris.ksm.generator.service;

import net.iubris.ksm.common.dtos.MandelbrotRequest;
import net.iubris.ksm.common.exceptions.KSMException;

/**
 * @author massimiliano.leone@iubris.net
 *         20 ago 2025
 */
public interface GeneratorService {

	void generate(final MandelbrotRequest mandelbrotRequest) throws KSMException;

}

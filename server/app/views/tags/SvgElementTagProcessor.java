package views.tags;

import static j2html.TagCreator.img;

import controllers.AssetsFinder;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.context.ITemplateContext;
import org.thymeleaf.model.IProcessableElementTag;
import org.thymeleaf.processor.element.IElementTagStructureHandler;
import play.Environment;

/**
 * Thymeleaf custom tag used to render images.
 *
 * <p>Usage example:
 * <li>{@code <cf:image name="some-name" alt="image description text" />}
 *
 *     <p>Optionally add {@code xmlns:cf="https://civiform.us/2024/html/image"} to an html tag to
 *     prevent editor warnings.
 */
public class SvgElementTagProcessor extends AbstractCiviformElementTagProcessor {
  private static final String CIVIFORM_SVG_RELATIVE_PATH = "Images/svg";

  private static final Logger logger = LoggerFactory.getLogger(SvgElementTagProcessor.class);

  public SvgElementTagProcessor(
      String dialectPrefix, AssetsFinder assetsFinder, Environment environment) {
    super(dialectPrefix, /* elementName= */ "svg", assetsFinder, environment);
  }

  @Override
  protected void doProcess(
      ITemplateContext context,
      IProcessableElementTag tag,
      IElementTagStructureHandler structureHandler) {
    try {
      String name = tag.getAttributeValue("name");
      String alt = tag.getAttributeValue("alt");

      Path assetPath = Paths.get(CIVIFORM_SVG_RELATIVE_PATH, name + ".svg");
      verifyAssetExists(assetPath);

      var imgTag =
          img()
              .withSrc(assetsFinder.path(assetPath.toString()))
              .attr("aria-hidden", true)
              .attr("role", "img")
              .withAlt(alt);

      structureHandler.replaceWith(imgTag.render(), false);
    } catch (RuntimeException ex) {
      logger.error(ex.getMessage(), ex);

      // Throw in dev/test environments to make it clear that the image
      // can't be found. When in prod mode just log since there is no
      // reason to block the app from working if an image can't be found.
      if (!environment.isProd()) {
        throw ex;
      }

      structureHandler.replaceWith("", false);
    }
  }
}

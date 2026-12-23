import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ==================== Общий интерфейс компонентов (для Composite, Decorator, Proxy, Adapter) ====================
interface GraphicComponent {
    void draw(String indent);
}

// ==================== 1. BRIDGE (Мост) ====================
// Реализация (Implementor)
interface Renderer {
    void renderShape(String shapeName, String color);
}

class VectorRenderer implements Renderer {
    @Override
    public void renderShape(String shapeName, String color) {
        System.out.println("[VectorRenderer] drawing " + shapeName + " with smooth vectors, color=" + color);
    }
}

class RasterRenderer implements Renderer {
    @Override
    public void renderShape(String shapeName, String color) {
        System.out.println("[RasterRenderer] drawing " + shapeName + " with pixels, color=" + color);
    }
}

// Абстракция (Abstraction)
abstract class Shape implements GraphicComponent {
    protected final Renderer renderer;
    protected final String color;

    protected Shape(Renderer renderer, String color) {
        this.renderer = renderer;
        this.color = color;
    }

    protected abstract String getShapeName();

    @Override
    public void draw(String indent) {
        System.out.println(indent + "-> Shape via Bridge:");
        renderer.renderShape(getShapeName(), color);
    }
}

class CircleShape extends Shape {
    public CircleShape(Renderer renderer, String color) {
        super(renderer, color);
    }
    @Override
    protected String getShapeName() { return "Circle"; }
}

class RectangleShape extends Shape {
    public RectangleShape(Renderer renderer, String color) {
        super(renderer, color);
    }
    @Override
    protected String getShapeName() { return "Rectangle"; }
}

// ==================== 2. FLYWEIGHT (Легковес) ====================
// Внутреннее общее состояние (Intrinsic state)
class GraphicStyle {
    private final String font;
    private final String textColor;

    public GraphicStyle(String font, String textColor) {
        this.font = font;
        this.textColor = textColor;
        System.out.println("  [Flyweight] Created NEW style: font=" + font + ", color=" + textColor);
    }

    public void applyStyle(String text, int x, int y) {
        System.out.println("  [Flyweight] Text '" + text + "' at (" + x + "," + y +
                ") using shared style font=" + font + ", color=" + textColor);
    }
}

// Фабрика легковесов с пулом
class StyleFactory {
    private static final Map<String, GraphicStyle> pool = new HashMap<>();

    public static GraphicStyle getStyle(String font, String textColor) {
        String key = font + "|" + textColor;
        GraphicStyle style = pool.get(key);
        if (style == null) {
            style = new GraphicStyle(font, textColor);
            pool.put(key, style);
        } else {
            System.out.println("  [Flyweight] Reused existing style for key: " + key);
        }
        return style;
    }

    public static int getPoolSize() {
        return pool.size();
    }
}

// Контекст с внешним состоянием (Extrinsic state)
class TextElement implements GraphicComponent {
    private final String text;
    private final int x, y;
    private final GraphicStyle style;

    public TextElement(String text, int x, int y, String font, String textColor) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.style = StyleFactory.getStyle(font, textColor);
    }

    @Override
    public void draw(String indent) {
        System.out.println(indent + "-> TextElement:");
        style.applyStyle(text, x, y);
    }
}

// ==================== 3. ADAPTER (Адаптер) ====================
// Старый несовместимый класс (Adaptee)
class LegacyLogo {
    public void displayOldBitmap(int code) {
        System.out.println("  [LegacyLogo] rendering old bitmap logo with internal code=" + code);
    }
}

// Адаптер, приводящий LegacyLogo к GraphicComponent
class LegacyLogoAdapter implements GraphicComponent {
    private final LegacyLogo legacyLogo;
    private final int logoCode;

    public LegacyLogoAdapter(LegacyLogo legacyLogo, int logoCode) {
        this.legacyLogo = legacyLogo;
        this.logoCode = logoCode;
    }

    @Override
    public void draw(String indent) {
        System.out.println(indent + "-> LegacyLogoAdapter:");
        legacyLogo.displayOldBitmap(logoCode);
    }
}

// ==================== 4. COMPOSITE (Компоновщик) ====================
class GraphicGroup implements GraphicComponent {
    private final String groupName;
    private final List<GraphicComponent> children = new ArrayList<>();

    public GraphicGroup(String groupName) {
        this.groupName = groupName;
    }

    public void add(GraphicComponent component) {
        children.add(component);
    }

    @Override
    public void draw(String indent) {
        System.out.println(indent + "+ Group: " + groupName + " (children: " + children.size() + ")");
        for (GraphicComponent child : children) {
            child.draw(indent + "   ");
        }
    }
}

// ==================== 5. DECORATOR (Декоратор) ====================
abstract class GraphicDecorator implements GraphicComponent {
    protected final GraphicComponent wrapped;

    protected GraphicDecorator(GraphicComponent wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void draw(String indent) {
        wrapped.draw(indent);
    }
}

class BorderDecorator extends GraphicDecorator {
    public BorderDecorator(GraphicComponent wrapped) {
        super(wrapped);
    }

    @Override
    public void draw(String indent) {
        System.out.println(indent + "[Decorator] Adding BORDER around element:");
        super.draw(indent + "  ");
    }
}

class HighlightDecorator extends GraphicDecorator {
    public HighlightDecorator(GraphicComponent wrapped) {
        super(wrapped);
    }

    @Override
    public void draw(String indent) {
        System.out.println(indent + "[Decorator] Adding HIGHLIGHT glow:");
        super.draw(indent + "  ");
    }
}

// ==================== 6. PROXY (Заместитель) ====================
class ProtectedGraphicProxy implements GraphicComponent {
    private final GraphicComponent realComponent;
    private final boolean hasAccess;

    public ProtectedGraphicProxy(GraphicComponent realComponent, boolean hasAccess) {
        this.realComponent = realComponent;
        this.hasAccess = hasAccess;
    }

    @Override
    public void draw(String indent) {
        System.out.println(indent + "[Proxy] Checking access for protected element...");
        if (!hasAccess) {
            System.out.println(indent + "[Proxy] ACCESS DENIED! Rendering blocked.");
            return;
        }
        System.out.println(indent + "[Proxy] Access granted. Delegating to real component:");
        realComponent.draw(indent + "  ");
    }
}

// ==================== 7. FACADE (Фасад) ====================
class PosterFacade {
    public void createAndRenderPoster(String rendererType, boolean allowSecretBlock) {
        System.out.println("=== FACADE: start building full poster ===");

        // Выбираем реализацию для Bridge
        Renderer renderer = "VECTOR".equalsIgnoreCase(rendererType)
                ? new VectorRenderer()
                : new RasterRenderer();

        // Composite: создаём основную группу постера
        GraphicGroup poster = new GraphicGroup("Main Poster");

        // Flyweight: два текста используют ОДИН и тот же стиль (font=Arial, color=White)
        System.out.println("-- Creating title and subtitle (Flyweight demo) --");
        GraphicComponent title = new TextElement("Big Summer Sale", 100, 50, "Arial-Bold", "White");
        GraphicComponent subtitle = new TextElement("Up to 50% off!", 100, 100, "Arial-Bold", "White");
        poster.add(title);
        poster.add(subtitle);

        // Bridge: фигуры рисуются через выбранный движок
        System.out.println("-- Creating shapes (Bridge demo) --");
        GraphicComponent bgCircle = new CircleShape(renderer, "Yellow");
        GraphicComponent bannerRect = new RectangleShape(renderer, "Red");
        poster.add(bgCircle);
        poster.add(bannerRect);

        // Adapter: подключаем старый логотип
        System.out.println("-- Adapting legacy logo (Adapter demo) --");
        GraphicComponent logo = new LegacyLogoAdapter(new LegacyLogo(), 777);
        poster.add(logo);

        // Decorator: оборачиваем заголовок в рамку и подсветку
        System.out.println("-- Decorating title (Decorator demo) --");
        GraphicComponent decoratedTitle = new HighlightDecorator(new BorderDecorator(title));
        // Удалим обычный title из группы и добавим декорированный (для наглядности создадим отдельную группу)
        GraphicGroup decoratedGroup = new GraphicGroup("Decorated Header");
        decoratedGroup.add(decoratedTitle);
        poster.add(decoratedGroup);

        // Proxy: защищённый блок (например, промокод) с проверкой прав
        System.out.println("-- Adding protected promo block (Proxy demo) --");
        GraphicComponent secretPromo = new TextElement("SECRET CODE: VIP2026", 200, 300, "Courier", "Gold");
        GraphicComponent protectedPromo = new ProtectedGraphicProxy(secretPromo, allowSecretBlock);
        poster.add(protectedPromo);

        // Отрисовываем весь Composite-постер
        System.out.println("\n-- Rendering full poster tree (Composite) --");
        poster.draw("");

        System.out.println("\n=== FACADE: done. Unique styles in Flyweight pool: " +
                StyleFactory.getPoolSize() + " ===");
    }
}

// ==================== 8. ГЛАВНЫЙ КЛАСС MAIN ====================
public class Main {
    public static void main(String[] args) {
        PosterFacade facade = new PosterFacade();

        // Сценарий 1: рендерим постер через VectorRenderer и с доступом к секретному блоку
        facade.createAndRenderPoster("VECTOR", true);

        System.out.println("\n======================================================\n");

        // Сценарий 2: рендерим через RasterRenderer, но без прав на секретный блок
        facade.createAndRenderPoster("RASTER", false);
    }
}
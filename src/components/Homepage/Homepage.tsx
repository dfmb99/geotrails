import React, {FC, useEffect, useState} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import './Homepage.css'
import {Animated} from 'react-animated-css'
import pegadasEspichel from "../../assets/pegadasEspichel.jpg"
import CaboSardao from "../../assets/CaboSardao.jpg"
import arrabida from "../../assets/arrabida.jpg"
import pedraParideira from "../../assets/pedraParideira.jpg"
import douro from "../../assets/douro.jpg"
import {MdKeyboardArrowLeft, MdKeyboardArrowRight} from "react-icons/all";


export interface ISlides {
    indicator: boolean;
    interval: number;
    controls: boolean;
    fade: boolean;
    loop: boolean;
}


interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Homepage: FC<IProps> = (props) => {

    const imgs = [arrabida, CaboSardao, pegadasEspichel, pedraParideira, douro]
    const [index, setIndex] = useState<number>(0)
    const [visible, setVisible] = useState<boolean>(true)
    const [selected, setSelected] = useState<number>(-1)
    const [id, setId] = useState<NodeJS.Timeout | null>(null)

    const leftClick = () => {
        setSelected((index + imgs.length - 1) % imgs.length)
    }

    const rightClick = () => {
        setSelected((index + 1) % imgs.length)
    }

    const select = (index: number) => {
        console.log('select index: '+index)
        setSelected(index)
    }

    useEffect(() => {
        console.log('selected: '+selected)
        if (selected !== -1)
            setVisible(false)
    }, [selected])

    useEffect(() => {
        console.log('visible: '+visible)
        if (!visible)
            setTimeout(() => setIndex(selected), 1000)
        else
            setSelected(-1)
    }, [visible])

    useEffect(() => {
        console.log('index: '+index)
        setVisible(true)
        if(id !== null)
            clearTimeout(id)
        setId(setTimeout(() => rightClick(), 10000))
    }, [index])

    return (
        <Animated className='wallpaper-wrapper' animationIn="fadeIn" animationInDuration={1000}
                  animationOutDuration={1000} animationOut="fadeOut" isVisible={visible}>
            <div style={{width: '100%', height: '100%'}}>
                <img src={imgs[index]} style={{width: '100%', height: '100%'}}/>
                <span onClick={leftClick} className='left-arrow-wrapper'><MdKeyboardArrowLeft/></span>
                <span onClick={rightClick} className='right-arrow-wrapper'><MdKeyboardArrowRight/></span>
                <span className='img-title-wrapper'>{props.idiom.homepage.slideTitle[index]}</span>
                <span className='img-description-wrapper'>{props.idiom.homepage.slideText[index]}</span>
                <div className='flex-wrapper'>
                    {imgs.map((img, i) => <div onClick={() => select(i)}/>)}
                </div>
            </div>
        </Animated>
    )
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))

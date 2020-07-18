import React, {FC, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {connect} from "react-redux";
import './GeoPoints.css'
import ListGeoPoints from "./ListGeoPoints/ListGeoPoints";
import {Badge, Button, Collapse, List, ListItem, ListItemIcon, TextField} from "@material-ui/core";
import {MdAccountCircle, MdExplore, MdKeyboardArrowDown, MdKeyboardArrowRight} from "react-icons/md";
import GeneralServices from "../../services/GeneralServices.json";
import {FaHome} from "react-icons/fa";

interface IProps extends RouteComponentProps<any>, StoreProps {

}

const GeoPoints : FC<IProps> = (props) => {

    const [collapseRock, setCollapseRock] = useState<boolean>(true)
    const [collapseDinosaur, setCollapseDinosaur] = useState<boolean>(true)
    const [collapseConstruction, setCollapseConstruction] = useState<boolean>(false)
    const [collapseFossil, setCollapseFossil] = useState<boolean>(false)
    const [collapseMineral, setCollapseMineral] = useState<boolean>(false)

    const [pageRock, setPageRock] = useState<number>(0)
    const [pageDinosaur, setPageDinosaur] = useState<number>(0)
    const [pageConstruction, setPageConstruction] = useState<number>(0)
    const [pageFossil, setPageFossil] = useState<number>(0)
    const [pageMineral, setPageMineral] = useState<number>(0)

    const goto = (url: string) => {
        props.history.push(url)
    }

  return (
    <div className='geopoints-wrapper'>

        <div className='geopoints-title-wrapper'>
            <span className='geopoints-welcome-wrapper'>
                <h3 >GeoPontos! Pontos de interesse geológico</h3>
            </span>
            <Button className='button-new-wrapper' onClick={() => goto(GeneralServices.paths.geopoint)}>Criar GeoPonto</Button>
            <Button className='button-new-wrapper'>Perto de Mim</Button>
        </div>

            <List className='geopoints-list-wrapper'>
            <ListItem button onClick={() => setCollapseRock(!collapseRock)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseRock ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Formações Rochosas</span>
            </ListItem>
            <Collapse in={collapseRock} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'ROCK'} by={'type'} order={''} page={pageRock} {...props} />
                    <Button hidden={ pageRock === 0} onClick={()=>setPageRock(pageRock-1)}>ver menos</Button>
                    <Button onClick={()=>setPageRock(pageRock+1)}>ver mais</Button>
                </div>
            </Collapse>


            <ListItem button onClick={() => setCollapseDinosaur(!collapseDinosaur)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseDinosaur ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Fosseis de Dinossauros</span>
            </ListItem>
            <Collapse in={collapseDinosaur} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'DINOSAUR'} by={'type'} order={''} page={0} {...props} />
                    <Button hidden={ pageDinosaur === 0} onClick={()=>setPageDinosaur(pageDinosaur-1)}>ver menos</Button>
                    <Button onClick={()=>setPageDinosaur(pageDinosaur+1)}>ver mais</Button>
                </div>
            </Collapse>

            <ListItem button onClick={() => setCollapseConstruction(!collapseConstruction)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseConstruction ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Construções Rochosas</span>
            </ListItem>
            <Collapse in={collapseConstruction} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'CONSTRUCTION'} by={'type'} order={''} page={0} {...props} />
                    <Button hidden={ pageConstruction === 0} onClick={()=>setPageConstruction(pageConstruction-1)}>ver menos</Button>
                    <Button onClick={()=>setPageConstruction(pageConstruction+1)}>ver mais</Button>
                </div>
            </Collapse>

            <ListItem button onClick={() => setCollapseFossil(!collapseFossil)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseFossil ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Fosseis</span>
            </ListItem>
            <Collapse in={collapseFossil} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'FOSSIL'} by={'type'} order={''} page={0} {...props} />
                    <Button hidden={ pageFossil === 0} onClick={()=>setPageFossil(pageFossil-1)}>ver menos</Button>
                    <Button onClick={()=>setPageFossil(pageFossil+1)}>ver mais</Button>
                </div>
            </Collapse>

            <ListItem button onClick={() => setCollapseMineral(!collapseMineral)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseMineral ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Mineral</span>
            </ListItem>
            <Collapse in={collapseMineral} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'MINERAL'} by={'type'} order={''} page={0} {...props} />
                    <Button hidden={ pageMineral === 0} onClick={()=>setPageMineral(pageMineral-1)}>ver menos</Button>
                    <Button onClick={()=>setPageMineral(pageMineral+1)}>ver mais</Button>
                </div>
            </Collapse>



        </List>


    </div>
  );
}

export default connect(stateToProps, dispatchToProps)(GeoPoints)
